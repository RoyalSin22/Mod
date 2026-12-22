# Encargo para ChatGPT — Rediseño visual del Custodio de las Cuatro Llaves (MOB-1)

**Decisión del autor (2026-12-16):** el rediseño visual del Custodio lo hace ChatGPT. Claude prepara el encargo, el contrato
técnico y la validación, e integra la entrega en el mod.

El combate ya está programado y no cambia (PR #14, `docs/MOB1_CUSTODIO.md`). Este encargo sustituye **solo lo visual**:
- el modelo (`geo/entity/custodio_cuatro_llaves.geo.json`);
- las animaciones (`animations/entity/custodio_cuatro_llaves.animation.json`);
- la textura (`textures/entity/custodio_cuatro_llaves.png`) y, si se quiere, una máscara emisiva.

El modelo actual es provisional: 9 cubos, 4 colores planos y lo genera `tools/models/gen_mob_models.py`.

## Cómo usarlo

1. **Prompt 1** (generación de imágenes). Pégalo en una conversación nueva de ChatGPT y genera la hoja de referencia y la
   tira de poses de ataque. Repite hasta que te guste. Guarda las imágenes en `tools/models/blockbench/ref/custodio_v2/`
   con los nombres de su `README.md`.
2. **Prompt 2** (en la misma conversación, con las imágenes elegidas). ChatGPT escribe y ejecuta un script de Python que
   produce los cuatro archivos de la entrega y te los da en un `.zip`. Descomprímelo en
   `tools/models/blockbench/ref/custodio_v2/entrega/`.
3. **Valida** la entrega:
   ```
   python3 tools/models/check_custodio_delivery.py tools/models/blockbench/ref/custodio_v2/entrega
   ```
   Si hay errores, pégaselos a ChatGPT con el **prompt 3** y repite. Los avisos se revisan con Claude.
4. **Pásale la entrega a Claude.** Claude la integra en `src/main/resources`, saca al Custodio del generador provisional,
   añade la capa emisiva si hay máscara y la prueba de recursos con los cargadores reales de GeckoLib. Después compila
   y deja el guion de prueba en partida.

## Contrato fijo (no se negocia sin cambiar el código)

Estos datos salen del código del mod. Si la entrega no los cumple, el Custodio se queda congelado o golpea fuera de
tiempo.

| Qué | Valor |
|---|---|
| Caja de colisión | 1,15 bloques de ancho × 2,35 de alto (18,4 × 37,6 px). El modelo puede sobresalir un poco con brazos y placas, sin pasar de 40 px de alto ni de ±16 px del centro |
| Identificador del geo | `geometry.custodio_cuatro_llaves` |
| Formatos | Geo de Bedrock `format_version` `1.12.0`; animaciones `format_version` `1.8.0` (GeckoLib 4.7.7) |
| Huesos obligatorios | `root` (en el suelo, pivote 0,0,0), `body` y `head`. Cualquier hueso que mueva una animación debe existir en el geo |
| Prefijo de las animaciones | Todas las claves empiezan por `animation.custodio_cuatro_llaves.` |
| Textura | PNG de 128×128 con `texture_width`/`texture_height` 128 en el geo (o 256×256 a doble densidad con 128 declarado). UV por caja (`box_uv`). Paleta corta: como mucho 40 colores |
| Máscara emisiva (opcional) | `custodio_cuatro_llaves_glowmask.png`, del mismo tamaño que la textura. Los píxeles con alfa > 0 brillan con el color de la textura base. Solo el núcleo y los ojos (menos del 15 % de la textura) |
| Tamaño | Hasta 160 cubos |

Animaciones (tiempos en segundos; 20 ticks = 1 s):

| Clip | Duración | Bucle | Pose de aviso visible desde | Contacto (el golpe) | Qué expresa |
|---|---|---|---|---|---|
| `idle` | libre (1,5–3 s) | sí | — | — | Respiración pesada de piedra; el núcleo late |
| `walk` | libre (1–1,5 s) | sí | — | — | Paso lento y pesado, sin rebote |
| `keys_turn` | **1,50 s** | no | 0,40 s | **1,00 s** | **Barrido de placas:** las cuatro placas del pecho se abren hacia los lados y barren hacia delante en un arco de 70° |
| `core_pulse` | **1,50 s** | no | 0,30 s | **1,10 s** | **Pulso del núcleo:** se encoge, el núcleo se carga y estalla en todas direcciones; brazos abiertos al estallar |
| `ground_seal` | **1,75 s** | no | 0,20 s | **1,20 s** | **Sello en el suelo:** alza los brazos (o una llave) y golpea el suelo; el golpe cae lejos, bajo el jugador |
| `stagger` | **2,00 s** | no | — | — | **Tambaleo al ser parado** (INT-2, fase D): retrocede medio paso, las placas se sueltan y el núcleo parpadea; aturdido; vuelve a la pose de reposo al final. Ver `docs/PROMPT_CHATGPT_TAMBALEO.md` |

En cada clip de ataque debe haber un fotograma clave en el contacto (±0,05 s). La pose de aviso tiene que leerse desde
15 bloques: es lo que permite esquivar. Después del contacto, la recuperación vuelve a la pose de reposo antes del final.

Opcionales (el código aún no los usa; se enganchan después): `hurt` (≈0,4 s), `death` (≈1 s, se queda en el último fotograma).

## Identidad (lore y dirección de arte)

- **Qué es:** un constructo de arenisca y cobre creado para proteger los mecanismos de un santuario excepcional. Cuatro llaves
  unidas a su estructura controlaban el acceso a las cámaras interiores. No juzga a quien se acerca: cierra el paso. Mide
  algo más de dos bloques y es lento, pesado y deliberado.
- **Forma:** cuerpo de bloques de arenisca tallada, con bordes y placas de cobre oxidado verde. Corona alta. Cuatro placas
  en cruz sobre el pecho, que son las que se abren en el barrido. En el centro, un núcleo de luz ritual ámbar. Las cuatro
  llaves de cobre cuelgan o están encastradas en la estructura, visibles en la silueta. Ojos de la misma luz ámbar.
- **Paleta:** arenisca apagada (beige y ocre), cobre oxidado (verde azulado) con aristas de cobre bruñido, sombras cálidas.
  **Un solo acento brillante:** el ámbar del núcleo y los ojos.
- **Prohibido:** sellos o piedras selladas como objeto (se retiraron del juego), armas en la mano, capas o tela, rasgos
  demoníacos, cuernos, fuego azul, aspecto de gólem de hierro vanilla, curvas (todo son cubos). Nada de linajes, razas,
  pactos ni herencias.
- **Coherencia con el mod:** debe verse del mismo mundo que el Osario Quebrado, el Errante Velado y el Escorificador de
  Hierro (fantasía oscura en bloques), pero claramente un constructo, no un no muerto.

---

## Prompt 1 — Hoja de referencia (generación de imágenes)

```
Hoja de referencia de personaje para un mob de Minecraft de estilo vóxel y fantasía oscura tipo Souls. Criatura: «Custodio
de las Cuatro Llaves», constructo guardián de 2,35 bloques de alto y 1,15 de ancho. Cuerpo de bloques de arenisca tallada,
bordes y placas de cobre oxidado verde con aristas de cobre bruñido, corona alta, cuatro placas de cobre en cruz sobre el
pecho con un núcleo de luz ritual ámbar en el centro, ojos de la misma luz ámbar, cuatro llaves de cobre grandes unidas a
la estructura (colgando de la cintura o encastradas en los hombros), brazos macizos, piernas cortas y anchas.
Imagen 1: cuatro vistas en una fila (frente, perfil izquierdo, espalda, tres cuartos), postura de reposo, fondo gris neutro
plano, proporciones de bloques de Minecraft (cubos y planos, sin curvas), luz arriba a la izquierda, paleta apagada con el
núcleo y los ojos como únicos acentos brillantes. Debajo, una regla de altura marcada en bloques (0, 1, 2, 2,35).
Imagen 2: tira de tres poses clave de ataque, de perfil y en tres cuartos: (a) placas del pecho abiertas a los lados antes
de barrer, (b) cuerpo encogido con el núcleo cargado y brillando más, (c) brazos en alto con una llave a punto de golpear
el suelo.
Sin texto salvo la regla, sin marcas de agua, sin armas, sin tela, sin fuego azul.
```

## Prompt 2 — Entrega técnica (en la misma conversación, con las imágenes elegidas)

```
Ahora convierte el diseño elegido en los archivos que usa el mod (Minecraft 1.21.1, Fabric, GeckoLib 4.7.7). Usa la
herramienta de Python. Escribe UN script, build_custodio.py, que solo use la biblioteca estándar y Pillow y que, al
ejecutarse, escriba estos cuatro archivos. Ejecútalo y dame un .zip con los cuatro archivos y el script.

1. custodio_cuatro_llaves.geo.json
   - Formato Bedrock "format_version": "1.12.0", una sola geometría con identifier "geometry.custodio_cuatro_llaves",
     texture_width 128, texture_height 128, visible_bounds_width 4, visible_bounds_height 3, visible_bounds_offset [0,1,0].
   - Unidades en píxeles (16 px = 1 bloque); el suelo está en y = 0 y el modelo mira hacia -Z.
   - Huesos obligatorios: "root" (pivote [0,0,0], sin cubos), "body" (hijo de root) y "head" (hijo de body).
     Recomendados: "core" (el núcleo), "plate_north", "plate_south", "plate_east", "plate_west" (las cuatro placas, cada una
     con su pivote en el borde que toca el pecho para que pueda abrirse), "crown", "arm_left", "arm_right", "forearm_left",
     "forearm_right", "leg_left", "leg_right" y "key_1"…"key_4" (las llaves).
   - Cubos con "origin", "size" y "uv" de caja (box UV). Rotaciones solo en múltiplos de 22,5° si hacen falta.
   - Límites: alto total ≤ 40 px; nada a más de 16 px del eje central en X o Z; como mucho 160 cubos.

2. custodio_cuatro_llaves.animation.json
   - "format_version": "1.8.0". Claves con el prefijo exacto "animation.custodio_cuatro_llaves.".
   - Clips y tiempos OBLIGATORIOS (no los cambies, el combate del servidor depende de ellos):
     idle (bucle, 1,5–3 s), walk (bucle, 1–1,5 s),
     keys_turn: 1.5 s, pose de aviso legible desde 0.4 s, CONTACTO a 1.0 s (barrido de placas en arco frontal de 70°),
     core_pulse: 1.5 s, carga desde 0.3 s, CONTACTO a 1.1 s (estallido del núcleo en todas direcciones),
     ground_seal: 1.75 s, aviso desde 0.2 s, CONTACTO a 1.2 s (golpe al suelo con los brazos o una llave).
   - Pon un fotograma clave exactamente en cada tick de contacto. La recuperación vuelve a la pose de reposo antes del final.
   - Solo canales rotation, position y scale; rotaciones en grados; ningún hueso que no exista en el geo.
   - stagger: 2.0 s, no es bucle. Tambaleo al ser parado: retrocede medio paso echando el cuerpo atrás (0–0.3 s), las
     placas del pecho se sueltan y cuelgan, el núcleo parpadea y la cabeza oscila aturdida (0.3–1.6 s) y vuelve a la pose
     de reposo exacta a 2.0 s. Sin desplazar "root" más de 4 px.
   - Opcional: hurt (≈0.4 s) y death (≈1 s, "hold_on_last_frame").

3. custodio_cuatro_llaves.png: 128×128, pintada con Pillow sobre el mapa de box UV de cada cubo (cada cara en su sitio).
   Pixel art con sombreado por cara (arriba más claro, abajo más oscuro), grietas en la arenisca, pátina verde en el cobre,
   aristas bruñidas. Como mucho 40 colores. Núcleo y ojos en ámbar saturado.

4. custodio_cuatro_llaves_glowmask.png: 128×128; opaco SOLO en los píxeles del núcleo y los ojos, transparente en el resto.

Al terminar, enumera: número de huesos y de cubos, alto total en píxeles, colores usados y, para cada clip de ataque, en
qué fotograma está el contacto. No inventes datos que no hayas calculado con el script.
```

## Prompt 3 — Corrección tras validar

```
He validado la entrega con el comprobador del mod y da estos errores y avisos:
<pega aquí la salida de check_custodio_delivery.py>
Corrige build_custodio.py para resolverlos sin cambiar los tiempos de las animaciones, vuelve a ejecutarlo y dame el .zip.
```

## Qué hace Claude con la entrega

1. Ejecuta `check_custodio_delivery.py` sobre `entrega/`.
2. Copia los archivos a `src/main/resources/assets/aptitudes/{geo,animations,textures}/entity/` y añade el Custodio a
   `HAND_MADE` en `tools/models/gen_mob_models.py`, para que el generador provisional no los sobrescriba.
3. Si hay máscara emisiva, añade la capa emisiva de GeckoLib al renderizador del Custodio
   (`client/render/MobRenderers.java`).
4. Crea `CustodioResourcesTest`, que carga el modelo con los cargadores reales de GeckoLib, como `OsarioResourcesTest`.
5. Compila, actualiza `docs/MOB1_CUSTODIO.md`, `CHANGELOG.md` y `docs/TESTING.md`, y te deja el guion de prueba en partida
   (lectura del aviso a 15 bloques, sincronía del contacto con el daño y silueta a distancia).
