---
name: aptitudes-estilo-vanilla
description: Usa cuando diseñes, encargues o revises arte o contenido visible o audible del mod — armas, objetos, iconos, bloques, estructuras, mobs, jefes, armaduras, modelos, texturas, pixel art, resolución 16x16/32x32/64x64, animaciones, partículas, efectos, sonidos o prompts de arte para Codex/ChatGPT — o cuando se diga que algo «no parece Minecraft», «no es vanilla» o tiene poco detalle.
---

# Estilo vanilla con alto detalle

## Principio

Dos reglas del autor, literales, y valen las dos a la vez:

> «el diseño de armas, bloques, estructuras, mobs, etc. tiene que parecer del Minecraft base, o sea vanilla»
>
> «la generación de los items, bloques, mecánicas, apartados gráficos y animaciones tenga alto detalle»

**La forma y la textura son vanilla; el detalle se gana en modelo, movimiento, partículas, sonido y reglas.**
Más píxeles o más colores no es más detalle: suele romper el estilo.

## Criterios comprobables

| Elemento | Criterio | Referencia medida en el JAR 1.21.1 |
|---|---|---|
| Textura de objeto | 16×16 (armas Maestro: 32×32), alfa 0 o 255, contorno del tono oscuro del material | 605 PNG: mediana 10 colores, p95 17, máx. 26; solo 1 con alfa parcial |
| Textura de bloque | 16×16 por cara (animada: tira de 16 de ancho), sin contorno | mediana 8 colores, p95 42 |
| Entidad | 1 téxel por píxel de modelo (1/16 de bloque) | densidad del modelo vanilla |
| Paleta | rampas cortas por material, sin degradados suaves ni ruido fotográfico | rampa de 5 tonos en `tools/textures/gen_items.py` |
| Luz | desde arriba-izquierda, igual en todas las piezas | `render` de `tools/textures/gen_items.py` |
| Armas | diagonal: mango abajo-izquierda, punta arriba-derecha | igual que las espadas vanilla |
| Geometría | cubos; siluetas reconocibles a distancia; rotaciones solo donde la silueta lo pide | |
| Estructuras | bloques vanilla (o propios 16×16 que casen con ellos), escala y materiales del bioma | |
| Sonido y partícula | breve, mono, coherente con el material; partículas de píxel cuadrado o de textura de bloque | `client/fx/ChunkParticle` usa la textura real del suelo |

Antes de dar por bueno un arte, ponlo al lado del recurso vanilla más parecido y compáralos al tamaño del juego, no ampliados.

## Dónde poner el detalle

| Quiero que se vea más rico | Hazlo así |
|---|---|
| Arma u objeto | silueta propia y sombreado por material; modelo 3D en mano (`*_3d.json`) si el autor lo pide |
| Mob o jefe | más cubos y huesos útiles, máscara emisiva, clips de reposo, aviso, golpe, daño y muerte |
| Ataque o habilidad | aviso legible antes del golpe, pose del cuerpo, partículas y sonido en el fotograma de impacto |
| Bloque | textura animada con `.mcmeta`, modelo con varios cubos, partículas al usarlo |
| Mecánica | reacción visible a cada estado (preparado, en espera, roto) y sonido propio |

## Excepción decidida: armas Maestro a 32×32

El autor comparó 16×16, 32×32 y 64×64 (2026-12-29) y eligió **32×32 nítido** para los iconos de las 20 armas Maestro
(`GUI_SIZE` en `tools/textures/weapon_art.py`; arte fuente 64×64). El resto de objetos y los bloques siguen a 16×16.

## Abierto: no lo des por decidido

- **Pantallas y HUD** usan hoy una línea «fantasía oscura» (kits de `textures/gui/`). El autor no ha dicho si la regla vanilla
  las incluye: no las rediseñes por tu cuenta; pregunta.

## Arte actual que no cumple (medido)

No lo cambies sin permiso del autor; no lo uses como modelo para arte nuevo.

- `sunset_astrolabe.png` es 32×32 (de `tools/textures/hd_items.py`); es el único objeto que no es 16×16, aparte de las armas Maestro.
- 21 de 93 texturas de objeto tienen alfa parcial (p. ej. anillos, llaves del Custodio y núcleos); el halo `+` de la plantilla lo produce.
- Entidades: `dismantled_guardian.png` (815 colores) y `ancient_automaton.png` (745) superan de largo el p95 vanilla (67).
- Densidad por encima de 1 téxel/píxel (mediana de caras norte): `errante_velado` ≈4,6, `faceless_colossus` ≈2,8, `escorificador_hierro` ≈1,2.
- `custodio_cuatro_llaves.png` tiene solo 3 colores (color plano).
- Iconos de rol (32×32, ~900 colores) y marcos del HUD (20×20, ~275 colores) no son pixel art vanilla (ver «Abierto»).

## Cómo medir un PNG

```bash
python3 -I -c 'import sys;from PIL import Image
for f in sys.argv[1:]:
    im=Image.open(f).convert("RGBA");p=list(im.getdata())
    print(f,im.size,len({q for q in p if q[3]}),"colores",sum(0<q[3]<255 for q in p),"semialfa")' <archivos.png>
```

## Errores comunes

- Subir la resolución para «añadir detalle»: cambia el tamaño del píxel junto a los objetos vanilla.
- Aceptar arte generado por IA sin normalizar: trae degradados, bordes suaves y fondo; pasa por el importador.
- Juzgar con la vista previa ampliada: comprueba a tamaño de inventario y en la mano.
- Encargar arte sin escribir los criterios: cópialos en el prompt (ver `docs/PROMPT_ARTE_ARMAS.md`).

## Lista de cierre

- [ ] Medido tamaño, colores y alfa de cada PNG nuevo.
- [ ] Comparado con el recurso vanilla equivalente.
- [ ] El detalle está en forma, movimiento o efectos, no en resolución.
- [ ] No se ha tocado lo abierto ni el arte existente sin permiso.
- [ ] Sin probar en partida se dice «sin probar en partida».

Para generar los archivos: skill `aptitudes-arte-audio`.
