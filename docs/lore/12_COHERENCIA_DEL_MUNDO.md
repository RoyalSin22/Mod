# 12 · Coherencia del mundo: seis mecánicas y su explicación

Punto **LOR-5** del plan maestro. Responde en un solo sitio a la pregunta «¿por qué pasa esto en el mundo?» para seis
mecánicas que ya existen. **Es documentación:** no cambia el juego ni añade textos.

Las decisiones D-42 a D-47 se tomaron el 2027-01-02. Etiquetas: las de [README.md](README.md). **VERIFICADO** = comprobado en el código; **CANON** = ya fijado en otro
archivo de esta carpeta (se cita) o aprobado aquí por el autor. Las cifras son los valores
por defecto de la configuración.

## 0. Reglas comunes

1. **Una sola explicación de fondo:** la Esencia (01 §1.4), que se desarrolla con práctica y experiencia. No es un
   recurso ni una barra.
2. **Nada de herencia:** todo se aprende como oficio (`AGENTS.md` §3; 03).
3. **Los Ecos no son las almas del juego** salvo decisión del autor (01 §1.5, C-06).
4. **Ninguna doctrina toma su poder de la Conciencia**, y la muerte de un jugador no la libera (01).
5. Un texto puede **callar** el porqué. Es preferible a fijar algo que luego contradiga una mecánica.

## 1. La Hoguera

**VERIFICADO** (`block/BonfireBlock`, `souls/SoulsManager`): al descansar se recupera vida y maná, se fija el punto de
reaparición, se rellenan los frascos y se compran niveles de alma con experiencia. Con una Ofrenda de renacimiento se
puede sustituir un rol; con el Damnorath o el Astrolabio se convoca el Eclipse.

**CANON:** es una institución que sobrevive de la Edad de los Gremios (02, período 4; 03).

**CANON (D-42, autor, 2027-01-02): opción A.** La B queda descartada.

| Opción | Explicación | Riesgo |
|---|---|---|
| **A** | Lugar de descanso de los gremios: en reposo lo practicado se asienta, y por eso ahí se «sube» | Ninguno conocido |
| B | La llama guarda impresiones de quienes descansaron en ella | Acerca la Hoguera a los Ecos y a las almas (regla 3) |

La Ofrenda se cuenta como **renunciar a un oficio para aprender otro**. **No afirmar:** por qué el jugador reaparece,
ni que la Hoguera lo resucite.

## 2. Élites y campeones

**VERIFICADO** (`elite/Elites`, `eliteChance` = 0,08): un 8 % de los monstruos es élite (1–2 modificadores, doble
vida) y una décima parte de ellos campeón (3 modificadores, cuádruple vida). La Amenaza sube la probabilidad.

**CANON:** durante el Eclipse, élites y campeones reciben la influencia temporal de la Conciencia y persiguen a sus
objetivos (06; `lore.aptitudes.event.eclipse_chronicle`). Fuera del Eclipse **existen sin ella**.

**CANON (D-43, autor, 2027-01-02): opción A.** La B queda descartada.

| Opción | Explicación | Riesgo |
|---|---|---|
| **A** | Criaturas que han desarrollado su Esencia (o lo que queda de ella, en los muertos) al sobrevivir mucho | «Los muertos» usa los Ecos como mecanismo: el texto debe dejarlo como hipótesis |
| B | Marcadas por perturbaciones del Velo | Hace del Velo la causa de algo cotidiano |

**No afirmar:** que toda élite sirva a la Conciencia.

## 3. La mancha de experiencia

**VERIFICADO** (`souls/SoulStainRules`, `soulStainLossPercent` = 25): al morir, la experiencia queda donde se cayó,
como llamas de alma que solo ve su dueño. Si muere antes de recuperarla, se pierde el 25 %.

**CANON:** ninguno.

**CANON (D-44, autor, 2027-01-02): opción A.** La B queda descartada.

| Opción | Explicación | Riesgo |
|---|---|---|
| **A** | Lo aprendido y aún no asentado queda ligado al lugar de la caída; solo su dueño lo reconoce | Ninguno conocido; enlaza con la Hoguera (opción A) |
| B | Es el Eco del propio jugador | Fusiona Ecos y almas (regla 3) y sugiere que el jugador muere de verdad |

**No afirmar:** que sea un alma, ni que otros puedan tomarla.

## 4. Vasos de vida

**VERIFICADO** (`temple/VesselRules`, `ReliquaryBlockEntity`): +1 corazón permanente por vaso, hasta 5; cada Templo
del Custodio da uno por jugador y cada vaso sirve una sola vez.

**CANON:** la Orden de los Cuatro Sellos preservó el templo (05, PROPUESTA en ese archivo).

**CANON (D-45, autor, 2027-01-02): opción A.** La B queda descartada.

| Opción | Explicación | Riesgo |
|---|---|---|
| **A** | Instrumentos de la Primera Era que fortalecen el cuerpo de quien los usa, guardados en los relicarios; agotados tras un uso | Ninguno conocido |
| B | Restos de los ensayos del Cónclave de la Permanencia | El Cónclave estudiaba conservar la conciencia, no alargar la vida; abre preguntas sobre de quién es lo guardado |

**No afirmar:** que contengan la vida o la Esencia de otra persona.

## 5. Dos roles

**VERIFICADO** (`role/RoleManager`): un rol principal y uno secundario; el secundario gana experiencia a la mitad
(`secondaryRoleXpMultiplier` = 0,5); dos de la misma categoría dan más experiencia de rol. Sustituir uno exige la
Ofrenda en la Hoguera.

**CANON:** en la Concordia, los maestros viajaban y los aprendices conocían técnicas de otros lugares
(`lore.aptitudes.faction.concordance`).

**CANON (D-46, autor, 2027-01-02):** el segundo oficio es una costumbre que queda de la Concordia. Se domina más despacio porque la
dedicación se reparte. **No afirmar:** que se herede, ni que haya combinaciones prohibidas.

## 6. Amenaza por distancia

**VERIFICADO** (`logic/ThreatRules`): en el Overworld, cada 700 bloques desde el punto de aparición sube un anillo
(máximo 5). Cada anillo da a los monstruos más vida, daño, probabilidad de botín extra y de élite. No afecta a jefes,
invocaciones, criaturas de evento ni con nombre.

**CANON:** ninguno. El mundo del jugador es el de la Era del Olvido, con ruinas (02, período 10).

**CANON (D-47, autor, 2027-01-02): opción A.** La B queda descartada.

| Opción | Explicación | Riesgo |
|---|---|---|
| **A** | Lejos de donde hubo quien las contuviera, las criaturas han tenido más tiempo para fortalecerse | Ninguno conocido; usa la opción A de las élites |
| B | El Velo es más frágil lejos | «Lejos» se mide desde el punto de aparición de cada mundo: difícil de justificar |

**No afirmar:** cifras de distancia en un texto del mundo (son configurables).

## Errores detectados al preparar este documento

Corregidos el 2027-01-02: el capítulo Élites del grimorio (8 % y botín de los campeones), el comentario de
`elite/Elites` y el mismo porcentaje en el `README.md` del proyecto. Siguen pendientes:

| Dónde | Dice | El código hace |
|---|---|---|
| README de esta carpeta | Los textos no están conectados al Grimorio | Se leen en la pestaña Crónicas (D-15) |
| 02 y 06 | El sacrificio está pendiente y los eventos van por calendario | El Damnorath ya convoca el Eclipse y el calendario se retiró (D-26) |
