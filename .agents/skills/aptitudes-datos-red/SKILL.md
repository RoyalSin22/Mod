---
name: aptitudes-datos-red
description: Usa cuando vayas a tocar la configuración (AptitudesConfig, config/aptitudes.json), persistencia (attachments, PersistentState, NBT, Codec), red (payloads C2S/S2C, paquetes, sincronización), recetas, contratos, grupos, logros o datos del mundo.
---

# Datos, configuración y red

**Principio:** el servidor manda. El cliente propone y muestra; todo lo que llega de él o de un archivo se valida antes
de usarse, y lo que ya está guardado en mundos existentes debe seguir leyéndose.

Lo que ya existe: `.agents/skills/aptitudes-datos-red/references/sistemas.md`.

## Configuración nueva

Ejemplo real (`partyShareRange`, COOP-1), en `src/main/java/dev/aptitudes/config/AptitudesConfig.java`:

```java
/** COOP-1: bloques a los que un miembro del grupo cuenta como presente…; 0 = sin límite. */
public int partyShareRange = 64;
// dentro de validated(...):
c.partyShareRange = clamp(c.partyShareRange, 0, 1024);
```

`validated` ya devuelve al valor por defecto cualquier número negativo, `NaN` o infinito; tú pones los límites.

1. Campo público con valor por defecto seguro y su límite en `validated(...)`.
2. Categoría en `src/main/java/dev/aptitudes/config/ConfigCategoryRules.java` (`ConfigCategoryRulesTest` la exige).
3. Texto `config.aptitudes.field.<campo>` en los idiomas (`ConfigTooltipRulesTest` lo exige; ver
   `.agents/skills/aptitudes-textos/SKILL.md`).
4. Fila en `docs/CONFIGURATION.md`.
5. Prueba en `src/test/java/dev/aptitudes/config/` (modelo: `PartyShareRangeValidationTest`: defecto, límites, negativo).

Los campos `int`, `double`, `boolean` y `String` salen solos en la pantalla y se editan por `ConfigEditPayload`
(permiso 2, `ConfigSync`). No cambies un valor por defecto de balance sin preguntar. Si el autor lo aprueba, los
archivos ya guardados conservan el viejo: hace falta una migración en
`src/main/java/dev/aptitudes/config/ConfigMigration.java` (subir `CURRENT` y llamarla en `AptitudesConfig.load`).

## Payload nuevo

1. `record` con `ID` y `CODEC` en `src/main/java/dev/aptitudes/network/` (modelo: `RoleActionPayload`, con cadenas
   acotadas: `PacketCodecs.string(64)`).
2. Regístralo en `ModNetworking.registerCommon` con `PayloadTypeRegistry.playC2S()` o `playS2C()`.
3. C2S: receptor en servidor que compruebe índices, permisos, pantalla abierta y estado. Si construye paquetes, abre
   pantallas o avisa a otros, limítalo con `allowed(player, "accion", ticks)` (`RequestLimiter`):

```java
ServerPlayNetworking.registerGlobalReceiver(ContractActionPayload.ID, (payload, context) -> {
	if (payload.offer() < 0 || payload.offer() >= ContractRules.OFFERS_PER_DAY) return;
	var player = context.player();
	if (!allowed(player, "contract", 3)) return;
	// …
});
```

4. S2C: comprueba `ServerPlayNetworking.canSend` si puede faltar el canal (como `ConfigSync.sync`); el receptor va en el
   código de cliente y toca la interfaz dentro de `context.client().execute(...)`.

## Persistencia

| Dato | Mecanismo | Modelo |
|---|---|---|
| De jugador o entidad | Data Attachment con Codec en `src/main/java/dev/aptitudes/data/ModAttachments.java` | `COOLDOWNS`; `copyOnDeath` si sobrevive a la muerte |
| Del mundo | `PersistentState` (`writeNbt`/`fromNbt`, `markDirty`) | `src/main/java/dev/aptitudes/party/PartyState.java` |

- Al leer NBT, acota tamaños y repara datos incoherentes (`PartyState.fromNbt` limita grupos y miembros).
- Campos nuevos con valor por defecto: un guardado antiguo no los tiene.
- Añadir al final de un enum o lista es seguro; renombrar, reordenar o borrar no (hay índices guardados).
- No cambies ids de registro.

## Recetas y datos

Recetas en `src/main/resources/data/aptitudes/recipe/`. Todo se fabrica en la Mesa del gremio
(`aptitudes:guild_crafting` o `aptitudes:guild_crafting_shapeless`), salvo la propia Mesa y las `ascended_*`
(`smithing_transform`); lo vigila `GuildRecipeResourcesTest`. Ejemplo: `src/main/resources/data/aptitudes/recipe/ancla_del_velo.json`.
Los logros no se editan a mano: `python3 tools/advancements/gen_advancements.py`.

## Comprobación

```bash
./gradlew test --tests 'dev.aptitudes.config.*'
./gradlew build
```

## Errores comunes

- Confiar en un índice, cantidad o nombre del cliente; calcular con `int` algo que puede desbordar (usa `long` y topes).
- Olvidar `markDirty()`: el cambio no se guarda.
- Registrar el receptor sin registrar antes el tipo de payload.
- Importar una clase de cliente desde el código común: el proyecto separa fuentes y el servidor dedicado no la tiene.
- Poner la fórmula dentro de una clase que carga registros: sácala a una clase pura para probarla.

## Lista de cierre

- [ ] Toda entrada del cliente validada en el servidor y con límite de frecuencia si hace falta.
- [ ] Configuración: defecto, límite, categoría, textos, fila en documentación y prueba.
- [ ] Un mundo y un `aptitudes.json` antiguos siguen cargando.
- [ ] Sistema nuevo anotado en `references/sistemas.md`.
- [ ] `./gradlew build` ejecutado; lo no probado en partida, dicho como tal.
