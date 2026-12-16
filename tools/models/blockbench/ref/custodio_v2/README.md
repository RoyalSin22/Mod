# Custodio de las Cuatro Llaves — rediseño visual (entrega de ChatGPT)

Encargo y contrato: `docs/PROMPT_CHATGPT_REDISENO_CUSTODIO.md`. Validador: `tools/models/check_custodio_delivery.py`.

Coloca aquí lo que produzca ChatGPT, con estos nombres:

| Archivo | Qué es |
|---|---|
| `01_hoja_referencia.png` | Prompt 1, imagen 1: frente, perfil, espalda y tres cuartos con la regla de altura |
| `02_poses_ataque.png` | Prompt 1, imagen 2: las tres poses clave (barrido, pulso, golpe al suelo) |
| `entrega/build_custodio.py` | Prompt 2: el script que genera los archivos (se conserva para poder regenerarlos) |
| `entrega/custodio_cuatro_llaves.geo.json` | Modelo |
| `entrega/custodio_cuatro_llaves.animation.json` | Animaciones (idle, walk, keys_turn, core_pulse, ground_seal) |
| `entrega/custodio_cuatro_llaves.png` | Textura 128×128 |
| `entrega/custodio_cuatro_llaves_glowmask.png` | Máscara emisiva (opcional) |

Antes de pasárselo a Claude:

```
python3 tools/models/check_custodio_delivery.py tools/models/blockbench/ref/custodio_v2/entrega
```

Nada de esta carpeta lo carga el juego: son referencias y la entrega sin integrar. Claude copia los archivos validados
a `src/main/resources/assets/aptitudes/` al integrarlos.
