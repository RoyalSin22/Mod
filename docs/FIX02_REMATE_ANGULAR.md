# FIX-02 — Piedra angular en el remate de combo (sinergia Y5)

## Parte 1 (hecha): elegir bien y no gastar la espera en balde

- Se prueba la piedra angular del rol principal y, si no tiene efecto en el remate o no llega a hacer nada, la del secundario
  (`role/ComboKeystoneRules`, puro, `ComboKeystoneRulesTest`).
- La sinergia Y5 se marca y la espera (`synergyY5KeystoneCooldownSeconds`, 20 s) se gasta solo si hubo efecto. Si no lo hubo, el
  siguiente remate vuelve a intentarlo.
- «Sin efecto» es: Tempestad sin enemigo a 5 bloques o con el daño rechazado, Santuario sin heridos, Baluarte con una absorción y
  una resistencia iguales o mejores ya activas.
- 6 plantillas (32 de las 60 sendas) no tenían efecto en el remate: las de la parte 2.

## Parte 2 (hecha; aprobada por el autor el 2026-12-23): las 6 plantillas que faltaban

Referencia, una vez cada 20 s: Tempestad hace 3 de daño a un enemigo, Santuario cura 2 en área, Espectro da un crítico y Baluarte
8 de absorción durante 6 s. Las cifras de abajo buscan quedar entre Tempestad y Espectro. Donde ya hay opción, se reutiliza.

| Plantilla | Sendas | Efecto en el remate | Cifras | Cuenta como «sin efecto» |
|---|---|---|---|---|
| Carnicería | 8 | Lo mismo que al matar: cura y Prisa II | 10 % de la vida máxima, 5 s (`keystoneCarnageHeal`, `keystoneCarnageHasteSeconds`) | Vida llena y Prisa igual o mejor |
| Sobrecarga | 6 | Adelanta el contador de la habilidad gratuita | +1 de 4 (`keystoneOverloadEvery`) | La próxima ya es gratuita |
| Detonación | 6 | Explosión en el rematado, sin cadenas, sin bloques ni aliados | 4 de daño a 3 bloques, incluido el rematado (`keystoneDetonationDamage`) | Ningún enemigo aceptó daño |
| Contagio | 6 | El veneno, la lentitud, el marchitamiento y el fuego del rematado pasan a enemigos cercanos | 2 enemigos a 4 bloques (`keystoneContagionTargets`), con la duración restante y un máximo de 5 s | El rematado no lleva efectos o no hay vecinos |
| Legión | 2 | Los esbirros a 16 bloques se curan y te curan | 20 % de su vida; tú, 1 por esbirro, máximo 3 | Sin esbirros, o todos sanos |
| Fortuna | 4 | Marca al rematado: si lo matas a tiempo, sube la probabilidad de botín extra | 5 s; el doble de `keystoneFortuneChance` (de 25 % a 50 %), nunca más de una tirada extra | El rematado ya murió, no es una criatura con botín o es un jefe |

Riesgos y decisiones:

- **Detonación** es la más fuerte contra grupos: 4 de daño por enemigo. Si molesta, 3 de daño la iguala a Tempestad.
- **Contagio** depende del rol: los remates marcial, sombrío y artesano ya dejan lentitud o marchitamiento; el arcano y el
  guardián no, así que ahí solo salta si otra habilidad aplicó algo.
- **Legión**: se descartó dar Fuerza I a los esbirros (+3 por golpe durante 5 s puede pasar de 40 de daño con tres esbirros).
- **Fortuna**: se descartó dar esmeraldas directamente, porque sería una granja de una cada 20 s.
- **Prioridad**: una de estas plantillas en el rol principal pasa por delante de la del secundario. Por ejemplo, Carnicería +
  Tempestad disparaba Tempestad y ahora dispara Carnicería mientras cure o renueve la Prisa.
- **Opciones a 0**: `keystoneDetonationDamage`, `keystoneContagionTargets` o `keystoneFortuneChance` en 0 dejan esa plantilla sin
  efecto también en el remate.
- **Técnica**: las cifras nuevas (20 %, 1, 3, 16 bloques, 5 s, ×2) son constantes de `role/ComboKeystoneRules`; no hay opciones de
  configuración nuevas. La explosión y la chispa no encadenan otras ni cuentan como golpes de combo.
