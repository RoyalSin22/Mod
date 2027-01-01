# ECO-1: inventario de fuentes y usos de los materiales

Extraído del código y los datos de la rama `claude/eco-1-inventario` (2026-12-27). Nada probado en partida.
**Actualizado con ECO-2** (rama `claude/eco-2-sobrantes`): las filas marcadas «ECO-2» cambiaron.
Rutas: `J:` = `src/main/java/dev/aptitudes/`, `D:` = `src/main/resources/data/aptitudes/`.

**Alcance:** 30 materiales, llaves, trofeos y consumibles que se acumulan. Fuera: armas, armaduras, accesorios, herramientas de alma,
objetos de rol, bloques y sus objetos, huevos de aparición, proyectiles visuales (`automaton_orb*`), grimorio y muñeco.
Las cuatro pociones de alquimia no son objetos registrados (son `potion` con contenido) y no se cuentan.

## 1. Resumen

Fuentes = vías distintas (élites, cofres, contratos…; todos los cofres cuentan como una). Usos = destinos distintos. Solo supervivencia.

| Material (`aptitudes:`) | Nombre es_es | Fuentes | Usos | Diagnóstico |
|---|---|---|---|---|
| `soul_shard` | Fragmento de alma | 11 | 12 | correcto; renovable (ECO-2: receta de la ficha) |
| `jiron_velo_espectral` | Jirón de Velo Espectral | 2 | 2 | correcto; renovable por Niebla (hay una vía no prevista, §3.3) |
| `nucleo_osario` | Núcleo del Osario | 2 | 1 | sumidero único; renovable por Niebla (§3.3) |
| `craneo_gran_osario` | Cráneo del Gran Osario | 1 | 2 | correcto; ECO-2: también contrato de sobrantes |
| `ancla_del_velo` | Ancla del Velo | 1 | 1 | sumidero único; limitado por templos |
| `llave_del_velo` | Llave del Velo | 1 | 1 | sumidero único; limitado por criptas |
| `custodian_key_copper`, `_iron`, `_gold`, `_diamond` | Llaves del Custodio | 1 c/u | 1 c/u | correcto; 1 juego por templo |
| `life_vessel` | Vaso de vida | 1 | 1 | correcto; limitado (1 por jugador y relicario, tope 5) |
| `resonador_del_umbral` | Damnorath | 1 | 1 | sumidero único; ECO-2: garantizado, 1 por templo (§3.2) |
| `sunset_astrolabe` | Astrolabio del Ocaso | 1 | 1 | sumidero único; pide un fragmento de eclipse (§3.2) |
| `eclipse_fragment` | Fragmento del eclipse | 1 | 2 | renovable solo tras tener Damnorath |
| `eclipse_core` | Núcleo del eclipse | 1 | 3 | correcto; uno por Heraldo (ECO-2: contrato) |
| `tower_core` | Núcleo del Centinela de la Torre | 1 | 3 | correcto; uno por torre (ECO-2: contrato) |
| `shrine_sigil` | Sello del Oráculo del Santuario | 1 | 3 | correcto; uno por santuario (ECO-2: contrato) |
| `warlord_medallion` | Medallón del Campeón del Campamento | 1 | 3 | correcto; uno por campamento (ECO-2: contrato) |
| `elite_essence` | Esencia de élite | 3 | 3 | correcto; renovable |
| `champion_heart` | Corazón de campeón | 3 | 3 | correcto; renovable, escaso sin cofres |
| `mastery_emblem` | Emblema de maestría | 4 | 2 | correcto; ECO-2: el sobrante va a contratos |
| `ultimate_core` | Núcleo definitivo | 3 | 1 | sumidero único |
| `ascended_template` | Plantilla de ascensión | 3 | 2 | correcto; ECO-2: el sobrante va a contratos |
| `armory_voucher` | Vale de armería | 3 | 2 | correcto; ECO-2: plantilla o contrato |
| `rebirth_offering` | Ofrenda de renacimiento | 3 | 1 | sumidero único; renovable |
| `herb_pouch` | Saquito de hierbas | 2 | 2 | correcto; renovable |
| `herb_petals` | Pétalos de hierbas | 1 | 1 (2 pociones) | sumidero único; renovable |
| `estus_flask` | Frasco de Estus | 3 | recargable | correcto; no se gasta |
| `ether_flask` | Frasco de Éter | 3 | recargable | correcto; no se gasta |
| `expedition_token` | Ficha de expedición | 1 | 1 | resuelto en ECO-2: receta (§3.1) |

Ninguno está **sin uso**.

## 2. Detalle

### 2.1 Cofres (probabilidad de al menos 1 por cofre)

Calculada a partir de pesos y tiradas de `D:loot_table/chests/*.json`, con tiradas enteras uniformes.

| Tabla (estructura) | Materiales del mod |
|---|---|
| `bonfire_shrine` | fragmento 59,8 % (1–4 por tirada); Estus 34,9 %; Éter 34,9 %; Ofrenda 22,2 % |
| `camp_bandit` | fragmento 37,3 %; plantilla 50 % |
| `camp_hunter` | fragmento 30 %; plantilla 50 % |
| `camp_warlock` | fragmento 45,3 %; Éter 25,5 %; plantilla 50 % |
| `camp_veil_cultist` | fragmento 52,8 % |
| `custodian_copper` / `_iron` / `_gold` | fragmento 52,9 / 55,5 / 53,7 %; esencia 44,8 % (hierro) y 43,2 % (oro); corazón 24 % (oro) |
| `custodian_diamond` | fragmento 61,1 %; corazón 43,5 %; vale 28,5 %; emblema 19,9 %; **Damnorath 100 %** (ECO-2) |
| `custodian_crypt` | fragmento 74,9 %; corazón 40,5 %; vale 40,5 %; emblema 22,5 % |
| `tower_floor` | fragmento 48 %; Estus 14,5 %; Éter 14,5 %; saquito 2,5 % |
| `tower_upper` | fragmento 70,7 %; Estus 36,4 %; Éter 36,4 %; emblema 19,8 %; saquito 5 %; plantilla 50 % |
| `tower_top` | fragmento 64,7 %; Ofrenda 24,6 %; emblema 31,8 %; núcleo definitivo 8,8 %; plantilla 100 % (1–2) |
| `three_towers_reward` (hasta 5 cofres, `J:dungeon/TowersControllerBlockEntity.java:339-345`) | plantilla 100 %; corazón 66,8 %; fragmento 78,9 % |
| `three_towers_supplies` | fragmento 29,4 % |

En los campamentos `bandit`, `hunter` y `warlock` la segunda reserva tiene una sola entrada y 0–1 tiradas: la plantilla sale al 50 %,
sea cual sea su peso (4, 2 y 2).

### 2.2 Fragmento de alma

Fuentes:
- Monstruos que mata un jugador: 5 % + 1 % por punto de suerte; Wither, Dragón, Warden y Guardián anciano: 4 (`J:logic/SoulTools.java:85-92`).
- Élites 1–2 y campeones 4–6, sin exigir que mate un jugador (`J:elite/Elites.java:232`).
- Criaturas de Niebla o Lluvia de brasas: 1 (25 %: 2), sin exigir jugador (`J:event/WorldEventManager.java:140`).
- Gran Osario: 6–10 por participante (`J:boss/GreatOssuaryEntity.java:367`, `J:boss/OsarioBossRules.java:20`).
- Coloso 8–12; Guardián y Autómata 6–9 (`J:boss/FacelessColossusEntity.java:301`, `GuardianEntity.java:208`, `AutomatonEntity.java:185`).
- Contratos: Élite 3, Legendario 3, más 0–2 por reputación desde Difícil (`J:contract/ContractRules.java:125`, `ContractManager.java:120`).
- Expediciones: 2 por defecto (`J:event/Expeditions.java:289`; alcanzable desde ECO-2, §3.1).
- Contratos de sobrantes (ECO-2): 6 fijos.
- Aldeano nivel 1: 1 por 6 esmeraldas, 12 usos por reposición (`J:world/GuildVillagers.java:56`).
- Receta `soul_shard.json`: 1 fragmento de eco → 2. Cofres (§2.1). Devolución de runas antiguas (`J:item/LegacyRunes.java:58`).

Usos:
- Recetas: `ancla_del_velo` 3, `llave_del_velo` 4, `rebirth_offering` 3, `estus_flask` 2, `ether_flask` 2, `soul_pickaxe/axe/shovel/hoe` 3,
  `arcane_revolver` 1, `expedition_token` 2 (ECO-2) (`D:recipe/`).
- Aldeano: segundo precio del vale (4; 3 por dos vales) y de la Ofrenda (2) (`J:world/GuildVillagers.java:67-78`).
- Reforja 8; Templado 12 y 16 (`J:forge/ForgeRules.java:52,59`).
- Mejora de frascos 8, 16 y 24 (`J:souls/FlaskRules.java`; tope por defecto, rango 2: 24 por frasco; rango 3: 48).
- El módulo PUZZLE de expedición solo **cuenta** los fragmentos del inventario, no los gasta (`J:event/Expeditions.java:214`).

### 2.3 Niebla, templos y cripta

| Material | Fuentes | Usos |
|---|---|---|
| Jirón | Errante de la Niebla en curso, 85 % y muerto por jugador (`D:loot_table/entities/errante_velado.json`, `J:mob/ErranteEntity.java:291`); tirada extra (§3.3) | `ancla_del_velo` 3; `llave_del_velo` 3 |
| Núcleo del Osario | Osario nacido en un evento, 85 % y muerto por jugador (`D:loot_table/entities/osario_quebrado.json`, `J:mob/OsarioEntity.java:229`); tirada extra (§3.3) | `ancla_del_velo` 2 |
| Cráneo | 1 por participante del Gran Osario (`J:boss/GreatOssuaryEntity.java:369`) | `llave_del_velo` 1 |
| Ancla | `D:recipe/ancla_del_velo.json` (+1 diamante) | abre la Puerta del Custodio y se consume (`J:temple/Temples.java:216`) |
| Llave del Velo | `D:recipe/llave_del_velo.json` | abre la trampilla de la cripta y se consume (`J:temple/Temples.java:240`) |
| Llaves del Custodio | las 4 al caer el Custodio (`J:temple/Temples.java:434-435`) | puerta de cámara de su metal y templo; se consume (`J:temple/Temples.java:267`) |
| Vaso de vida | Relicario, 1 por jugador (`J:temple/TempleBlocks.java:211`) | +1 corazón, se consume (`J:temple/LifeVesselItem.java:70`); tope `lifeVesselMax` 5 (`J:temple/VesselRules.java:10`) |

La Niebla solo se convoca con el contrato `SOUL_FOG` (`J:contract/ContractManager.java:62`), de dificultad Normal o mayor (reputación ≥ 100
o rol Maestro), con `fogCooldownDays` = 10. El calendario está retirado (`J:event/WorldEventManager.java:206`).

### 2.4 Eclipse

| Material | Fuentes | Usos |
|---|---|---|
| Damnorath | solo `D:loot_table/chests/custodian_diamond.json` (ECO-2: reserva propia, 1 por cofre) | Hoguera: inicia el Eclipse, se consume (`J:item/DamnorathItem.java:34-35`) |
| Astrolabio | `D:recipe/sunset_astrolabe.json` (4 bloques de hierro, 4 de cobre, 1 fragmento de eclipse) | Hoguera: inicia el Eclipse, se consume (`J:block/BonfireBlock.java:50`) |
| Fragmento del eclipse | criaturas del Eclipse: Heraldo 8, campeón 3, élite 1, resto 10 % → 1 (`J:event/EclipseRules.java:94-99`, `EclipseManager.java:130`) | Astrolabio 1; poción Velo del eclipse (`J:alchemy/AlchemyPotions.java:43`) |
| Núcleo del eclipse | Heraldo (`J:boss/BossManager.java:308-312`) | núcleo de arma y mejora de frascos (§2.5) |

### 2.5 Núcleos de jefe

`tower_core`, `shrine_sigil`, `warlord_medallion`, `eclipse_core` son `BossCoreItem` (`J:item/ModItems.java:189-194`).
- Fuente: 1 al morir el jefe nombrado (`J:boss/BossManager.java:308-314`): Centinela (`J:world/TowerFeature.java:96`), Oráculo
  (`J:world/BonfireShrineFeature.java:49`), capitán de todo campamento (`J:world/CampFeature.java:171`), Heraldo.
  Cantidad por estructura finita; en un mundo sin borde, renovable explorando.
- Uso 1: núcleo de arma de evolución en la Mesa del gremio, +0,5 de daño, uno de cada tipo, máximo 3
  (`J:world/GuildDeskBlock.java:32-33`, `J:boss/BossManager.java:329`, `BossRules.java:7,59`).
- Uso 2: cualquier núcleo, 1 por rango de frasco (`J:souls/FlaskUpgrades.java`, `FlaskScreenHandler.java:164`).
- Uso 3 (ECO-2): contrato de entrega de sobrantes.

### 2.6 Élites y progresión

Aparición (`J:elite/Elites.java:99-102`): `eliteChance` 0,08 por monstruo; una décima parte de ellos, campeón (0,8 %). Amenaza la sube.

| Material | Fuentes | Usos |
|---|---|---|
| Esencia de élite | élite 50 % → 1; campeón 2–3 (`J:elite/Elites.java:235-240`). Coloso 3, Guardián y Autómata 2. Cofres de oro y hierro del Custodio | 11 recetas de accesorio (1 c/u); poción Frenesí (`J:alchemy/AlchemyPotions.java:42`); Reforja 1 (`J:forge/ForgeScreenHandler.java:106`) |
| Corazón de campeón | campeón 100 % (`J:elite/Elites.java:234`); Coloso 1; cofres (§2.1) | `ascended_*` 1 por pieza (4 el set); `amulet_of_the_phoenix` 1; Templado 1 y 2 (3 por arma) |
| Emblema de maestría | `mastery_emblem.json` (4 oro, 4 diamantes, 1 bloque de esmeralda); aldeano nivel 4, 24 esmeraldas, 2 usos (`J:world/GuildVillagers.java:74`); contrato Legendario 1/4 (`ContractManager.java:124`); cofres | evolución a Maestro, se consume (`J:role/RoleManager.java:149-151`) |
| Núcleo definitivo | `ultimate_core.json` (4 fragmentos de eco, 2 alientos de dragón, 2 bloques de diamante, 1 estrella del Nether); aldeano nivel 5, 5 bloques de esmeralda, 1 uso (`GuildVillagers.java:80`); `tower_top` | evolución a Definitivo (`RoleManager.java:150`) |
| Plantilla de ascensión | campeón 10 % (`J:item/AscendedRules.java:24`); cofres; canje de vale (`J:item/ArmoryVoucherItem.java:31`) | 4 recetas `ascended_*` de herrería, 1 por pieza |
| Vale de armería | aldeano nivel 3 (32 esmeraldas + 4 fragmentos) y nivel 5 (2 vales: 30 + 3); contrato Élite 1/3, o Difícil con reputación ≥ 300 1/4 (`ContractRules.java:126-127`); cofres de diamante y cripta | clic derecho → 1 plantilla |

Las esmeraldas de esos precios salen también de vender al aldeano 6 cueros o 12 huesos (`J:world/GuildVillagers.java:57-58`).
El juego base toma como mucho 2 ofertas al azar por nivel y el nivel 1 define 3 (no comprobado aquí).

### 2.7 Consumibles

| Material | Fuentes | Usos |
|---|---|---|
| Ofrenda de renacimiento | receta (3 fragmentos, 1 oro, 1 vela); aldeano nivel 4 (20 esmeraldas + 2 fragmentos); `bonfire_shrine` y `tower_top` | Hoguera, para cambiar de rol (`J:item/RebirthOfferingItem.java:41`) |
| Saquito | `herb_pouch.json` (cuero, 2 flores, semillas → 2); `tower_floor`, `tower_upper` | curar (`J:item/HerbPouchItem.java:47`); `herb_petals.json` |
| Pétalos | `herb_petals.json` (1 saquito) | pociones Maná y Vigor del bosque (`J:alchemy/AlchemyPotions.java:41,44`) |
| Estus / Éter | receta; aldeano nivel 2 (10 esmeraldas); cofres | cargas que se recargan (`J:item/SoulFlaskItem.java:60`); mejora de rango |
| Ficha de expedición | ECO-2: `expedition_token.json` (brújula, 2 fragmentos, 2 papeles); pestaña creativa | inicia una expedición (`J:event/Expeditions.java:82`) |

### 2.8 Cuellos de botella de vanilla

- Núcleo definitivo: estrella del Nether (Wither), aliento de dragón y 4 fragmentos de eco (ciudad antigua; también compiten con
  la receta `soul_shard.json`). La oferta del aldeano (5 bloques de esmeralda) los evita.
- Armadura Ascendida: 4 piezas de netherita.
- Evolución a Definitivo: además del núcleo pide haber derrotado a Wither, Dragón o Warden.

## 3. Hallazgos

ECO-2 resuelve 1 y 2, y en parte 7 y 8 (contratos de sobrantes). El resto sigue igual.

1. **[Resuelto en ECO-2: receta en la Mesa del gremio] La ficha de expedición no tenía fuente.** Antes de ECO-2 no había receta, botín, oferta, comando ni entrega en Java; `Expeditions.start` solo se llama
   desde el objeto. En supervivencia no se podía iniciar una expedición, pero el tablón sí ofrecía contratos `EXPEDITION` en dificultad
   Élite y Legendario (`J:contract/ContractRules.java`, `kindsFor`), que no se podían completar.
2. **[Resuelto en ECO-2: Damnorath garantizado] El Eclipse dependía de un único cofre.** Sin calendario, solo lo inician Damnorath, el Astrolabio o un operador. El Astrolabio pide
   un fragmento que solo dan criaturas de un Eclipse: el primero de un mundo exige Damnorath (cofre de diamante; antes 10,2 % por templo, ahora 100 %).
   Sin él no hay fragmentos, Núcleo del eclipse, poción Velo del eclipse ni contratos de ese evento o jefe completables.
3. **Jirón y Núcleo pueden salir fuera de la Niebla (leído en código, sin reproducir).** `ErranteEntity.dropLoot` y
   `OsarioEntity.dropLoot` filtran por evento, pero la tirada extra de Amenaza (`J:logic/ThreatManager.java:68,250`; anillos I–V) y la
   piedra angular Fortuna (`J:ability/Keystones.java:319`) llaman a la tabla de botín directamente y se saltan el filtro. Desde GEN-2
   hay Errantes y Osarios naturales, que Amenaza no excluye. El 85 % de la tabla se sigue aplicando.
4. **Textos del grimorio desfasados** (`es_es.json`):
   - `guide.aptitudes.drops.body`: los campeones ya no sueltan «una pieza de armadura de rol» ni los cofres dan armaduras; el aldeano
     no vende «casi todo» (ni esencia, ni corazón).
   - `guide.aptitudes.recipes.body`: sigue la línea «Armadura de rol: … material del rol», retirada en V80.
   - `guide.aptitudes.guild.body`: dice que vende «materiales de rol»; no hay esa oferta.
   - `guide.aptitudes.armor.body`: la plantilla no sale de los cofres del Custodio ni de la cripta (dan vales); omite torres,
     campamentos y Tres Torres, que sí la dan.
5. **Bestiario:** los jefes nombrados listan `soul_shard` como botín principal (`J:guide/BestiaryRules.java`, `boss(...)`), pero
   `BossManager` solo suelta el núcleo; los fragmentos son el 5 % genérico (o la tirada de élite).
6. **Comentarios de `ModItems` desfasados:** el Cráneo dice «sin uso hasta la receta» (ya existe) y el Fragmento «material de sets»
   (ya no hay sets de rol).
7. **Demanda finita frente a fuentes renovables** (sobrantes previsibles):
   - Núcleos: como mucho 3 por arma de evolución y 2 por frasco (rango por defecto); hay 20 armas posibles por jugador.
   - Emblema y núcleo definitivo: uno por rol y evolución.
   - Plantilla: 4 por set; el campeón, los cofres y los vales siguen dando.
   - Corazón: 4 (set) + 3 por arma + 1 amuleto.
   - Llaves, Relicario y Damnorath dependen de templos, y el Vaso tiene tope de 5.
8. **[Resuelto en ECO-2: contrato de sobrantes] Sin trofeo sobrante reutilizable:** el Cráneo solo sirve para la llave, y cada Niebla da uno más aunque no queden criptas.
9. **Caídas sin jugador:** élites, campeones y criaturas de evento sueltan material aunque mueran por el entorno (granjas posibles).

## 4. Ideas para ECO-2 (propuestas originales; sin monedas nuevas)

Hechas: receta de la ficha, Damnorath garantizado y contratos de entrega. Las demás siguen sin aprobar o aplazadas.

- Dar fuente a la ficha de expedición (receta en la Mesa del gremio o oferta del aldeano), o retirar los contratos `EXPEDITION`.
- Segunda vía al primer Eclipse: receta del Astrolabio sin fragmento, o Damnorath garantizado en el cofre de diamante.
- Aplicar el filtro de evento también a las tiradas extra (corrección, no balance).
- Contratos de entrega de núcleos, cráneos o emblemas sobrantes a cambio de fragmentos o esmeraldas.
- Desmontar plantillas o vales sobrantes en fragmentos.
- Usar el Cráneo sobrante como decoración o como pieza de un contrato encadenado.

## 5. Método y límites

- Método: registro de objetos, las recetas y tablas de `D:`, y búsqueda de cada constante `ModItems.*`, `Temples.*` y `Expeditions.TOKEN`
  en `src/main/java`.
- No comprobado: nada en partida ni en un mundo; frecuencia de las estructuras (no se calcula botín por hora); las ofertas y la
  reposición del juego base; datapacks o botín de vanilla que un mod externo cambie; botín de los jefes si además salen como élites;
  si los cofres de las estructuras antiguas coinciden con las actuales.
- Las probabilidades de §2.1 son por cofre y no dicen cuántos cofres tiene cada estructura.
