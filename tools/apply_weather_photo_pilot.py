"""Install the generated-photo pilot into the existing editorial reader.
Usage: python tools/apply_weather_photo_pilot.py --resources /path/to/drawable-nodpi
No UI redesign, release approval, or network access.
"""
import argparse
import hashlib
import json
from pathlib import Path
import shutil
import subprocess
import sys

ROOT = Path(__file__).resolve().parents[1]
PATH = ROOT / 'content/draft/weather_observation_es.json'
DEST = ROOT / 'app/src/debug/res/drawable-nodpi'
ASSETS = {
    'photo_weather_cirrus': '32b856e1cf8e190b4628d379595aff4fae6532fd3511b83ddf56441db0a28471',
    'photo_weather_layer_uncertain': '0c7d9a84d5ffb495e56558467ecef7d82bf3c369fd7ca29898e6c49da6f8a54c',
    'photo_weather_cumulus': '5704cd70ada312889b7505e09bf05c82e8521385a4b6bb879929be496efa90b3',
    'photo_weather_cumulonimbus': '45815b346dd2c8b0842e889b9b5ec31274ebd90038c382c5d8748c86f9d32505',
}

def step(text, asset=None, alt=None):
    return {'text': text, 'assetId': asset, 'alt': alt}

CHANGES = {
    'minutes': 9,
    'summary': 'Las nubes aportan indicios sobre la atmósfera, pero no constituyen una previsión. Reconoce tres formas características y practica cómo distinguir una capa nubosa de género incierto. Las imágenes son recreaciones fotográficas generadas por IA, no registros de observaciones meteorológicas reales.',
    'steps': [
        step('Cirros (Ci). Observa los filamentos blancos y finos, de aspecto sedoso, que se curvan sobre el cielo azul. La forma fibrosa es un rasgo orientativo; no permite deducir por sí sola la evolución del tiempo.', 'photo_weather_cirrus', 'Recreación fotográfica de nubes blancas y fibrosas en un cielo azul sobre colinas lejanas.'),
        step('Capa nubosa: identificación incierta. Los estratos (St) suelen formar una capa baja y relativamente uniforme; los estratocúmulos (Sc) pueden mostrar elementos redondeados u ondulados. En esta imagen hay una capa gris con ondulaciones: no se puede asignar con seguridad un género. Compárala con el atlas oficial de la OMM.', 'photo_weather_layer_uncertain', 'Recreación fotográfica de un cielo gris cubierto por una capa de nubes con ondulaciones; género sin confirmar.'),
        step('Cúmulos (Cu). Fíjate en los contornos abultados, las partes iluminadas y la base de las nubes. Su aspecto recuerda al algodón. En esta escena los cúmulos destacan sobre el cielo azul; no interpretes su presencia como garantía de estabilidad.', 'photo_weather_cumulus', 'Recreación fotográfica de nubes abultadas blancas con bases grises sobre un paisaje verde.'),
        step('Cumulonimbos (Cb). Busca un gran desarrollo vertical y, en este ejemplo, una cima extendida parecida a un yunque. Pueden asociarse a tormentas. Si oyes truenos, interrumpe la observación y busca un edificio cerrado y sólido o un vehículo cerrado con techo rígido, si puedes llegar con seguridad.', 'photo_weather_cumulonimbus', 'Recreación fotográfica de una gran nube de tormenta con cima en forma de yunque y cortina de precipitación al fondo.'),
        step('Practica desde un lugar seguro: anota la hora, la forma, la extensión y los cambios observados. Compara tus notas con la guía de identificación del Atlas Internacional de Nubes. Si la imagen o la observación no permiten distinguir el género, registra la duda.'),
        step('Comprueba la previsión y los avisos oficiales antes de decidir una salida. Autoevaluación: explica las diferencias entre filamentos, abultamientos y una nube de gran desarrollo vertical. ¿Por qué una capa gris no basta para distinguir estratos de otros géneros? No uses esta ficha como método de pronóstico.'),
    ],
    'limitations': 'Introducción visual a cuatro géneros, con tres ejemplos generados orientativos y un ejercicio de incertidumbre. No son fotografías documentales ni constituyen una clave completa de identificación. No certifica altura, género, intensidad ni evolución meteorológica. Pendiente de revisión humana cualificada.',
}

def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--resources', type=Path, required=True)
    args = parser.parse_args()
    original = PATH.read_bytes()
    entries = json.loads(original)
    matches = [e for e in entries if e['id'] == 'weather_cloud_shapes' and e['locale'] == 'es']
    if len(matches) != 1:
        raise SystemExit('No se encuentra una ficha única de nubes.')
    entry = matches[0]
    if entry['reviewStatus'] != 'demo' or entry['reviewerRole'] is not None or entry['revisionDate'] is not None:
        raise SystemExit('Se conserva el estado de revisión existente; no se modifica una ficha aprobada.')
    if entry['steps'][0]['assetId'] not in ('diagram_weather_cloud_forms', 'photo_weather_cirrus'):
        raise SystemExit('La ficha cambió; revisar antes de sustituir sus pasos.')
    for asset, digest in ASSETS.items():
        src = args.resources / (asset + '.webp')
        if not src.is_file():
            raise SystemExit(f'Falta {src}')
        data = src.read_bytes()
        if data[:4] != b'RIFF' or data[8:12] != b'WEBP' or hashlib.sha256(data).hexdigest() != digest:
            raise SystemExit(f'Integridad incorrecta: {src}')
        target = DEST / src.name
        if target.exists() and target.read_bytes() != data:
            raise SystemExit(f'No se sobrescribe un recurso distinto: {target}')
    entry.update(CHANGES)
    for warning in ['Las imágenes generadas son ejemplos educativos, no fotografías de observaciones reales.']:
        if warning not in entry['warnings']:
            entry['warnings'].append(warning)
    if 'Confundir una recreación fotográfica con una observación real.' not in entry['mistakes']:
        entry['mistakes'].append('Confundir una recreación fotográfica con una observación real.')
    # The OMM links already present in the entry are preserved.
    DEST.mkdir(parents=True, exist_ok=True)
    created = []
    try:
        for asset in ASSETS:
            src = args.resources / (asset + '.webp')
            target = DEST / src.name
            if not target.exists():
                shutil.copyfile(src, target)
                created.append(target)
        PATH.write_text(json.dumps(entries, ensure_ascii=False, indent=2) + '\n', encoding='utf-8')
        subprocess.run([sys.executable, str(ROOT / 'tools/validate_content.py')], cwd=ROOT, check=True)
    except BaseException:
        PATH.write_bytes(original)
        for target in created:
            target.unlink(missing_ok=True)
        raise
    print('Piloto instalado: 4 imágenes verificadas por SHA-256; 6 pasos; estado demo conservado.')

if __name__ == '__main__':
    main()
