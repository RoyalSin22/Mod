# Encargo para un agente con el MCP de Blockbench: tambaleo («stagger») del Escorificador (INT-2, fase D)

**Para quién:** un agente (Claude u otro) con el **MCP de Blockbench** conectado, en el ordenador del autor. Esta es la
alternativa a `docs/PROMPT_CHATGPT_TAMBALEO.md`: se trabaja sobre el proyecto editable de Blockbench y no a mano sobre el JSON.
Solo cubre al **Escorificador de Hierro**. El Custodio todavía no tiene proyecto `.bbmodel` (su rediseño está pendiente) y su
tambaleo va en `docs/PROMPT_CHATGPT_REDISENO_CUSTODIO.md`.

## Cómo usarlo

1. Abre Blockbench con el MCP conectado y con el plugin de GeckoLib («GeckoLib Animation Utils») instalado.
2. Abre en el agente una conversación en la carpeta del repositorio (`Mod`) y pégale el **prompt** de abajo.
3. Cuando termine, valida en la terminal:
   ```
   python3 tools/models/check_stagger_clip.py escorificador src/main/resources/assets/aptitudes/animations/entity/escorificador_hierro.animation.json
   ```
   Tiene que decir `0 errores`. Los avisos se revisan.
4. Pásale los dos archivos cambiados a Claude (`tools/models/blockbench/escorificador_hierro.bbmodel` y
   `src/main/resources/assets/aptitudes/animations/entity/escorificador_hierro.animation.json`), o súbelos a la rama
   `claude/int2-combate-avanzado`. Claude pone `MobMoves.ESCORIFICADOR_STAGGER_READY = true`, compila y lo deja listo para probar.

## Prompt

```
Trabaja con el MCP de Blockbench. Proyecto: tools/models/blockbench/escorificador_hierro.bbmodel (formato GeckoLib, box UV),
del mod de Minecraft «Aptitudes» (1.21.1, GeckoLib 4.7.7). Es el «Escorificador de Hierro»: un autómata de hierro y escoria de
unos 2,7 bloques de alto, lento y pesado, con chimenea en la espalda y rejilla en el pecho. Ya tiene tres animaciones: idle,
walk y slam.

OBJETIVO: añadir UNA animación nueva, «stagger» (tambaleo de cuando el jugador le para un golpe con el escudo y queda
aturdido 2 segundos), y exportar el animation.json. No toques nada más.

REGLAS ESTRICTAS
- No modifiques el modelo (cubos, huesos, pivotes, UV, textura) ni las animaciones idle, walk y slam: ni un fotograma.
- Nombre exacto: stagger (sin prefijo). Duración: 2.0 s. Modo de bucle: «Play once» (no loop, no hold). Snapping 20.
- Solo canales rotation y position (scale no hace falta). Sin expresiones Molang: solo números.
- Solo huesos existentes: root, body, head, chest, grille, chimney, arm_left, shoulder_left, forearm_left, hand_left,
  arm_right, shoulder_right, forearm_right, hand_right, leg_left, shin_left, knee_left, foot_left, leg_right, shin_right,
  knee_right, foot_right.
- En 0.0 s y en 2.0 s, TODOS los huesos que animes deben estar exactamente en reposo: rotation [0,0,0] y position [0,0,0].
- root no se desplaza más de 4 px en ningún momento (la caja de colisión no se mueve).
- Interpolación catmullrom (o lineal donde haga falta un golpe seco).

COREOGRAFÍA (valores orientativos en grados y píxeles; ajústalos mirando la vista previa)
- 0.00 s: reposo.
- 0.15 s — retroceso seco: body rotation X -18 (el tronco se echa HACIA ATRÁS, alejándose de su frente); head rotation X -12;
  arm_left rotation Z -25 y arm_right Z 25 (los brazos se abren como si el golpe rebotara); root position Z +3 (medio paso
  atrás). Si en la vista previa el tronco se inclina hacia delante, invierte el signo de X en body y head.
- 0.30 s — pie atrás: leg_right rotation X 20, shin_right X -15, foot_right X -8; leg_left X -6.
- 0.30–1.60 s — aturdido: tronco algo hundido (body X -8 de media) con una oscilación lenta de lado a lado: body Z +6 en 0.55,
  -6 en 0.95, +5 en 1.30, 0 en 1.60; head Z con desfase (-10 en 0.65, +10 en 1.05, -6 en 1.40, 0 en 1.60). Brazos colgando:
  arm_left/arm_right rotation Z volviendo a ±8 con un pequeño balanceo; forearm_left/forearm_right X 15. La rejilla tiembla:
  grille rotation X +2/-2 cada 0.10 s entre 0.30 y 1.00. La chimenea da un tirón: chimney rotation X -10 en 0.20 y 0 en 0.60.
- 1.60–2.00 s — se recompone: todos los huesos vuelven a reposo; en 2.00 s todo a [0,0,0] (root también).
Que se lea desde 15 bloques: el retroceso tiene que ser claro y el balanceo, lento.

AL TERMINAR
1. Reproduce la animación en la vista previa y haz una captura en 0.15 s, 0.95 s y 2.0 s para comprobarla.
2. Guarda el proyecto en tools/models/blockbench/escorificador_hierro.bbmodel.
3. Exporta las animaciones con el plugin de GeckoLib («Export Animations») SOBRESCRIBIENDO
   src/main/resources/assets/aptitudes/animations/entity/escorificador_hierro.animation.json, con format_version "1.8.0".
   No exportes el geo (no hace falta y no debe cambiar).
4. Comprueba que idle, walk y slam del JSON exportado son idénticos a los de antes, que stagger dura 2.0 s y que no es bucle.
   Ejecuta: python3 tools/models/check_stagger_clip.py escorificador src/main/resources/assets/aptitudes/animations/entity/escorificador_hierro.animation.json
   Si hay errores, corrígelos en Blockbench y vuelve a exportar. Enséñame la salida final y las tres capturas.
No hagas commit ni push.
```

## Notas para Claude al integrarlo

- Comprobar con `git diff --stat` que solo cambian el `.bbmodel` y el `.animation.json`, y que el geo queda igual.
- Si el exportador reordena las claves o cambia el formato numérico de `idle`/`walk`/`slam`, el validador lo marcará como
  cambio: se compara el contenido JSON (no el texto), así que solo falla si cambian valores.
- Después: `ESCORIFICADOR_STAGGER_READY = true` en `mob/ai/MobMoves`, `./gradlew build` (lo comprueba `StrikeTagsTest`) y el
  paso 7 de la sección «Fase D» de `docs/TESTING.md`.
