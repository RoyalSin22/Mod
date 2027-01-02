# Aptitudes — Mod de habilidades y atributos (Fabric 1.21.1)

Sistema RPG con tres capas que se combinan:

- **10 habilidades** que suben **por uso**: Minería, Excavación, Tala, Agricultura, Combate, Tiro con arco, Defensa, Agilidad, Pesca y Encantamiento. Cada una da una bonificación pasiva por nivel.
- **Progresión estilo Souls**: 8 atributos (Vigor, Mente, Aguante, Fuerza, Destreza, Inteligencia, Fe y Suerte) que se suben **en una Hoguera**, pagando **niveles de XP vanilla**. Al morir, tu XP queda en el suelo y puedes recuperarla.
- **Maná + recurso de rol**: todas las habilidades gastan Maná; cada rol tiene además un recurso propio (Furia, Sangre, Chi…) que **potencia** sus habilidades.
- **20 roles** (clases) en **5 categorías**. Eliges uno **principal** y uno **secundario**; ambos conservan su progreso, árbol de talentos, habilidades equipables y evoluciones. Nivel máximo inicial 50, una senda exclusiva por rol y una piedra angular al final.
- **Evolución de roles**: Base → **Maestro** → **Definitivo** (nivel + prueba + ítem), con títulos propios, una **habilidad característica** al llegar a Maestro (tecla `Z`) y una **definitiva** al llegar a Definitivo (tecla `R`).
- **16 habilidades legendarias** (tecla `H`; se eligen en el árbol de talentos): la exclusividad por servidor es opcional y está desactivada por defecto.
- **Armas, la Armadura Ascendida, accesorios y cuatro pociones propias**, con recetas consultables en el grimorio.
- **Templo del Custodio** subterráneo en desierto y badlands: cisterna, alas en espiral, prueba de combate, guardián, cámaras de metal y Vasos de vida (+1 corazón permanente, hasta 5). Plano en [`docs/V89_REDISENO_TEMPLO.md`](docs/V89_REDISENO_TEMPLO.md).
- **Fortaleza de las Tres Torres**: barbacana, murallas rotas, dos torres de vigilancia y Torre del Mariscal con el Coloso;
  botín de exploración y cámara final. Plano en [`docs/V88_REDISENO_ESTRUCTURAS.md`](docs/V88_REDISENO_ESTRUCTURAS.md).
- **Torre en ruinas y campamentos**: torre de cinco pisos con patio roto; campamentos de cuatro formas y siete tipos,
  con contratos para eliminar a sus capitanes. Plano en [`docs/V90_REDISENO_TORRE_CAMPAMENTOS.md`](docs/V90_REDISENO_TORRE_CAMPAMENTOS.md).
- **Niebla de almas**: el Errante Velado anuncia el sector de su barrido con un contorno cian y puede debilitar
  a varios objetivos. Heraldo de la Muerte lo reconoce como no muerto. Los
  ejemplares del evento pueden soltar un Jirón de Velo Espectral.
- **Grimorio** con bestiario que se desbloquea al vencer a cada criatura o jefe, progreso, buscador, marcadores y sendas de cada rol (v61).
- **Jefes animados** con ataques anunciados. El Coloso Sin Rostro muestra la armadura agrietada al entrar en su segunda fase
  y mantiene el avance de la embestida hasta contactar, chocar o completar su recorrido.
- **GUI** rediseñada (`K` atributos/habilidades, `J` roles, `G` cambiar elemento, `U` ver un objeto en el grimorio desde un inventario), **HUD** de energía, enfriamientos y elemento activo, **comandos** y **configuración JSON**.

## Créditos y licencia
Licencia MIT. Procedencia del arte (parte generada con IA, parte dibujada por programa), audio sintetizado y textos: ver [`CREDITS.md`](CREDITS.md). Licencias de las dependencias: [`LICENSES.md`](LICENSES.md).

## Documentación técnica

- [Osario Quebrado V84](docs/V84_OSARIO_FASE5.md) integrado con cuatro ataques avisados, diez clips, máscara emisiva
  y sonidos propios. Compilación y combate comprobados. Resultados y aprobación del autor en la
  [validación en Minecraft](docs/V84_OSARIO_FASE6.md).
- [docs/ROADMAP_APTITUDES.md](docs/ROADMAP_APTITUDES.md): estado real, cambios y pendientes.
- [docs/BALANCE.md](docs/BALANCE.md): fórmulas, límites y decisiones de balance.
- [docs/CONFIGURATION.md](docs/CONFIGURATION.md): todas las opciones y su validación.
- [docs/TESTING.md](docs/TESTING.md): pruebas automatizadas y manuales.

## Requisitos

| Componente | Versión |
|---|---|
| Minecraft | 1.21.1 |
| Java (JDK) | 21 |
| Fabric Loader | ≥ 0.16.0 |
| Fabric API | 0.116.6+1.21.1 (cualquier versión para 1.21.1 debería servir) |
| GeckoLib | 4.7.7 (obligatoria desde v63, para los jefes animados) |
| Player Animation Library (PAL) | 1.1.6+mc.1.21.1 (obligatoria desde V78, para las animaciones del cuerpo del jugador; MIT) |
| Gradle | 8.14.3 (incluido mediante el wrapper) |

> La versión del mod sale del número de commits (240 → 2.4.0); sin historial de git, de `mod_version` en
> `gradle.properties`. Las versiones de las dependencias están en `gradle.properties`. Si alguna no se resuelve, consulta las vigentes en <https://fabricmc.net/develop>.

## Compilar y probar

```bash
./gradlew build          # JAR en build/libs/aptitudes-<versión>.jar (p. ej. 2.4.0 con 240 commits)
./gradlew runClient      # lanza el cliente de desarrollo
./gradlew runServer      # lanza un servidor dedicado de desarrollo
```

Para instalarlo, copia el JAR en `.minecraft/mods/` junto con Fabric API. **Servidor y clientes** deben tener el mod para usar la GUI.

## Mecánicas

### Maestría (v43, fase 1)

Al alcanzar el máximo de una habilidad, la XP nueva que sobre suma maestría. Los roles también la
ganan al máximo, siempre a partir del nivel 50. Cada punto amplifica un 0,5 % las pasivas de esa
habilidad, hasta +10 % inicialmente. Para roles aumenta la eficiencia energética de sus habilidades:
con +10 %, un coste de 20 pasa a 20/1,10 ≈ 18,18. No aumenta rangos ni modifica hitos.

El primer punto cuesta 1000 XP extra y cada siguiente cuesta 250 más. Se guarda al morir, reconectar
y reiniciar. K mantiene las diez tarjetas y muestra M seguido de los puntos en dorado al máximo;
sus tooltips muestran la XP acumulada. La cabecera resume las maestrías principal/secundaria.
Comandos de XP, creativo y espectador no generan maestría. Véanse los límites y opciones en
`docs/CONFIGURATION.md`. El autor confirmó las pruebas en partida de T4–T6 el 2026-11-06.

### Amenaza (v43, fase 2)

Alejarse de la aparición del Mundo Normal aumenta la dificultad de las criaturas hostiles nuevas:
zona tranquila antes de 1000 bloques, luego anillos I–V cada 1000 bloques. Por anillo ganan +15 % de
vida base, +10 % de daño y mayor probabilidad de élite. Las bajas de un jugador en supervivencia tienen
un 10 % por anillo de conseguir una tirada adicional de su tabla de botín, sin XP extra ni duplicar equipo.
En V: +75 % de vida base, +50 % de daño, 50 % de tirada extra y probabilidad natural de élite de 5 % a 11,25 %.

Se conserva el anillo de aparición al mover la criatura o recargar el mundo; los monstruos antiguos ya
comprobados no se escalan retroactivamente. Jefes, esbirros/invocaciones, eventos y criaturas con nombre
previo quedan fuera. Una criatura convertida por la tirada natural de élite conserva su amenaza aunque
reciba el nombre generado de élite. El HUD avisa cuatro segundos al cambiar de anillo, sin mensajes de chat.
`threatEnabled` y otros seis parámetros permiten ajustarlo desde la configuración del servidor.
Ver fórmulas, límites y pruebas pendientes en `docs/BALANCE.md`, `docs/CONFIGURATION.md` y `docs/TESTING.md`.

### Alquimia (v42)

El soporte de pociones permite destilar Maná (4 de energía por segundo durante 10 s), Frenesí
(+15 % de velocidad de ataque durante 60 s), Velo del eclipse (−20 % de daño de criaturas de eventos
durante 90 s) y Vigor del bosque (Regeneración I durante 30 s y Saturación I instantánea).
Los pétalos nuevos se extraen del Saquito de hierbas en la cuadrícula de fabricación. También se usan
Esencia de élite y Fragmentos del eclipse. Las pociones admiten las formas arrojadiza y persistente
vanilla; repetir una dosis renueva el efecto sin sumar su potencia.

Un Herbolista principal o secundario a 8 bloques destila un 50 % más rápido y prolonga las pociones
un 50 % (sin aumentar potencia ni efectos instantáneos). Abrir el soporte le da prioridad mientras siga
conectado, en ese mundo y a no más de 32 bloques. Solo uno recibe XP por elaboración: las tres primeras
dan 4 XP base y las siguientes reducen su rendimiento hasta cero dentro de una ventana de cinco minutos.
Cambiar de soporte, morir, reconectar o reiniciar no borra ese historial. Creativo y espectador no cuentan.
El capítulo «Alquimia» muestra las recetas reales y permite desplazarse; las siete opciones están
documentadas en `docs/CONFIGURATION.md`. La comprobación de destilado en partida sigue pendiente.

### Tutorial guiado (v44)

El servidor recuerda seis objetivos personales: obtener el grimorio, comprar un nivel de alma en una
Hoguera, elegir rol principal, usar una activa con éxito, encadenar cinco golpes y fabricar en la Mesa
del gremio. Cada paso da una esmeralda una sola vez (máximo seis); no concede XP ni objetos de evolución.
Las acciones realizadas fuera de orden se recuerdan, y las recompensas se entregan en orden. Si el
inventario está lleno, la recompensa espera hasta que haya espacio. El historial se conserva al morir,
reconectar y guardar el mundo; se reconocen el rol y nivel de alma previos al instalar v44.

El HUD recuerda el paso actual; puedes ocultarlo con Mayús + O → Tutorial o `showTutorial: false` en
`config/aptitudes-client.json`, sin detener el progreso. `/aptitudes tutorial` y su subcomando `status`
muestran objetivos y recompensas cobradas. `/aptitudes tutorial skip` omite permanentemente el tutorial
y cancela las recompensas pendientes; repetirlo no concede nada. Ningún subcomando afecta a otro jugador.
El cliente muestra solo datos recibidos del servidor. El combo requiere el sistema de combos activado
y un umbral de remate de al menos cinco golpes. Las acciones nuevas en creativo/espectador no cuentan
y no se entregan recompensas en esos modos.

### Muñeco de entrenamiento (ENT-1)

Blanco fijo para medir el daño. Se fabrica en la Mesa del gremio (1 bloque de heno y 3 palos), se coloca con clic sobre un bloque
y se recoge golpeándolo agachado con la mano vacía (un Monje que pegue así lo recoge en vez de medir).

- La barra de acción muestra a cada jugador el último golpe, el daño total y el DPS; la cuenta se reinicia tras 5 s sin golpes.
- Clic derecho con la mano vacía alterna su armadura entre 0, 10 y 20 puntos (empieza en 0, se guarda y reinicia las cuentas).
- No se mueve, no ataca ni muere; `/kill` y el vacío sí lo eliminan. No tiene gravedad: si se rompe el bloque de
  debajo, se queda flotando.
- Las habilidades lo tratan como enemigo, pero golpearlo no da XP, botín, avance de contratos, curas ni recurso de rol.
- Excepciones (combo, contadores que cambian el daño, efectos de área que no saltan sobre él): «Límites conocidos» de
  [el diseño](docs/superpowers/specs/2026-12-24-muneco-entrenamiento-design.md).
- Sin probar en partida.

### Grupos cooperativos (v29)

Pulsa `P` (cambiable en Controles) para abrir el menú de grupo. Invita a jugadores conectados; las invitaciones
caducan a los 60 segundos y se aceptan o rechazan desde el mensaje. También están `/party invite`, `/party accept`,
`/party reject`, `/party leave`, `/party kick`, `/party list`, `/party pvp` y `/party share <0–50>`.

El líder puede compartir del 0 al 50 % de la XP de combate y de rol de combate con cada integrante conectado,
incluidos quienes estén en otra dimensión. Esa XP no se descuenta al atacante ni vuelve a repartirse. Los grupos
dan además hasta un 20 % de XP adicional a todos, según sus miembros conectados. El grupo admite hasta cinco
jugadores y se guarda en el estado del Mundo Normal. Los aliados no se dañan entre sí por defecto; el líder puede
activar fuego amigo. Las habilidades de apoyo que seleccionan jugadores cercanos priorizan exclusivamente al grupo.
El HUD muestra rol, salud y atenuación para integrantes desconectados o en otra dimensión.

### Habilidades: cómo se gana XP y qué bonificación dan

| Habilidad | Fuente de XP | Bonificación pasiva por nivel (por defecto) |
|---|---|---|
| Minería | Piedra base (1) y minerales (10). Sin XP con Toque de seda | +2 % de velocidad en bloques de pico |
| Excavación | Bloques de pala (1) | +2 % de velocidad en bloques de pala |
| Tala | Troncos (4) | +2 % de velocidad en bloques de hacha |
| Agricultura | Cultivos maduros (5) | +1 % de probabilidad de cosecha doble |
| Combate | Muertes cuerpo a cuerpo (vida máx. de la víctima × 0,5) | +1 % de daño de ataque (sobre el total) |
| Tiro con arco | Muertes con proyectil (vida máx. × 0,6) | +1,5 % de daño de flecha |
| Defensa | Daño recibido de entidades (× 1,0) | +0,1 de dureza de armadura |
| Agilidad | Cada 10 bloques esprintados (2) | +0,2 % de velocidad de movimiento |
| Pesca | Cada pez capturado (12) | +0,02 de suerte, +0,4 % de captura doble |
| Encantamiento | Cada objeto encantado en la mesa (25) | +1 % de reembolso de 1 nivel, +0,4 de maná máximo |

XP necesaria para pasar del nivel *L* al *L+1*: `xpBase · (L+1)^xpExponent` (20 · (L+1)^1,35 por defecto). El nivel máximo por defecto es 50.

### Atributos estilo Souls (valor de cada punto, por defecto)

| Atributo | Efecto por punto |
|---|---|
| Vigor | +0,7 de vida máxima |
| Mente | +3,5 de maná máximo y +0,05 de maná/s |
| Aguante | +0,35 de armadura |
| Fuerza | +0,175 de daño cuerpo a cuerpo |
| Destreza | +0,7 % de velocidad de ataque |
| Inteligencia | +1,4 % de daño de hechizos, explosiones y ataques a distancia de habilidades |
| Fe | −0,7 % de enfriamiento (junto con Mente clara y Presteza, máximo −60 %) |
| Suerte | +0,14 de suerte |

(v27: valores −30 % respecto a versiones anteriores. Un `config/aptitudes.json` ya creado conserva los
antiguos: borra esas líneas para recibir los nuevos.)

Máximo 99 puntos por atributo. Las 10 habilidades por uso siguen subiendo y dando sus bonificaciones, pero ya **no dan puntos** (`pointsPerSkillLevel = 0`).

### Hoguera y subida de nivel

- **La Hoguera** se fabrica en la Mesa del gremio con `·S· / BCB` (S = espada de hierro, B = piedra, C = fogata). Al descansar en ella (clic derecho) recuperas toda la vida y el maná, fija tu **punto de reaparición** y se abre la pantalla de subida de nivel.
- **Subir de nivel:** los puntos que prepares por encima de los libres se **compran como niveles de alma**. Cada nivel cuesta `1 + nivel / 3` niveles de XP vanilla (máximo 30, configurable). La pantalla muestra el coste y la XP que tienes antes de confirmar.
- **Mancha de XP:** al morir, **toda** tu XP (no solo los 100 puntos de vanilla) queda en el lugar de la muerte, marcada con llamas de alma que solo tú ves. Si vuelves a ese punto la recuperas; si mueres antes, la mancha anterior se pierde. Se desactiva con `keepInventory` o con `soulsBloodstain = false`.

### Reforja y Templado de armas

- En la **Mesa del gremio**, vacía la cuadrícula y el cursor y abre **Reforjar arma**. Coloca la hoja o
  foco de tu rol activo, una Esencia de élite y ocho Fragmentos de alma. Elige **Reserva** para gastar
  menos energía en las activas equipadas con el arma en la mano principal, o **Impulso** para cargar más
  recurso de rol al acertar con el arma a criaturas hostiles.
- Descansa en una **Hoguera** y abre **Templar arma**. El rango I cuesta un Corazón de campeón y doce
  Fragmentos de alma. El rango II cuesta dos Corazones y dieciséis Fragmentos. El rango se conserva
  al cambiar de afijo. Revisa el efecto y los ingredientes antes de confirmar y recoge el arma de su
  ranura. Los dos talleres están disponibles en supervivencia y aventura.

## Roles

**Principal + secundario.** Ocupar una ranura vacía es gratis; sustituir un rol ya elegido activa un enfriamiento (`roleChangeCooldownMinutes`, 30 min de juego por defecto). El progreso de cada rol se conserva aunque deje de estar activo, pero solo los dos roles activos ganan XP y aplican sus nodos. El secundario gana el 50 % de la XP (`secondaryRoleXpMultiplier`).

**Árbol.** Cada rol tiene 4 nodos con 3 rangos cada uno:

```
[Pasiva A] (nv 1)  ──►  [Pasiva B] (nv 8)
[Activa A] (nv 3)  ──►  [Activa B] (nv 12)
```

Cada rango cuesta 1 punto del rol y exige 5 niveles más que el anterior. Puntos por rol = `1 + nivel / 3` (11 puntos al nivel 30 para 12 rangos posibles, así que siempre hay que elegir).

**Habilidades activas.** Ranuras `V` y `B` para las activas A y B del rol principal; `N` y `M` para las del secundario (se pueden cambiar en Controles). La energía base es 100 y regenera 2 por segundo. Si una habilidad no tiene objetivo o no hay espacio para usarla, **no** gasta energía ni entra en enfriamiento.

| Rol | XP de rol | Pasiva A | Activa A | Pasiva B | Activa B | Ítem |
|---|---|---|---|---|---|---|
| Bersérker | Golpes con hacha | Piel dura (resistencia al empuje, dureza) | Furia (Fuerza + Velocidad) | Sed de sangre (+daño según la vida que falta) | Grito de guerra (empuja, debilita, ralentiza) | Hacha de bersérker |
| Mago | Bastón arcano y hechizos | Afinidad arcana (+energía y regeneración) | Bola de fuego (impacto en área, no quema bloques) | Mente clara (−enfriamiento de todas las habilidades) | Parpadeo (teletransporte corto) | Bastón arcano (rayo, gasta energía) |
| Asesino | Golpes con daga | Sombra (agacharse más rápido; invisible al agacharse desde el rango 2) | Desvanecerse (invisibilidad; los mobs te pierden) | Puñalada (+daño por la espalda) | Paso sombrío (te teletransporta tras el objetivo) | Daga (ataque muy rápido) |
| Herbolista | Cosechar cultivos, flores y bayas | Savia vital (regeneración pasiva) | Bálsamo (cura en área a jugadores) | Inmunidad herbal (veneno, hambre, descomposición) | Espinas venenosas (veneno en área) | Saquito de hierbas (cura, consumible) |
| Ingeniero | Redstone y mecanismos, llave, pistola de plasma | Ingeniería (+alcance con bloques, +velocidad de rotura, +armadura) | Propulsores (impulso) | Batería (+energía, regeneración, salto y caída segura) | Torreta (gólem de hierro temporal) | Llave inglesa + Pistola de plasma |
| Lancero | Golpes con lanza o tridente | Alcance (+alcance de ataque) | Embestida (carga con daño) | Carga (+daño al esprintar) | Barrido (daño circular) | Lanza (+1 de alcance) |
| Espadachín | Golpes con espada | Filo (+daño con espadas) | Danza de espadas (Prisa + Velocidad) | Parada (probabilidad de anular golpes) | Contraataque (anula y devuelve el siguiente golpe) | Katana (rápida) |
| Paladín | Martillo sagrado, dañar no-muertos, bloquear con escudo | Castigo sagrado (+daño a no-muertos) | Escudo divino (Absorción + Resistencia) | Aura protectora (Resistencia a aliados cercanos) | Juicio (daño en área, ×2 a no-muertos; cura aliados) | Martillo sagrado |
| Nigromante | Tomo, drenaje y daño de sus esbirros | Comunión oscura (energía y vida por muertes cercanas) | Alzar esbirros (zombis/esqueletos aliados) | Drenaje vital (robo de vida, también de esbirros) | Toque mortal (drenaje en área) | Tomo nigromántico (rayo que roba vida) |
| Druida | Plantar retoños, criar animales, usar el cayado | Hijo del bosque (bonos en bosques) | Raíces (inmoviliza) | Crecimiento (los cultivos cercanos crecen solos) | Forma de oso | Cayado de roble (abona 3×3) |
| Mercader | Comerciar con aldeanos | Regateo (Héroe de la aldea permanente) | Ojo del tasador (Suerte + revelar criaturas) | Bolsillos profundos (esmeralda extra al comerciar) | Soborno (1 esmeralda: los enemigos dejan de atacar) | Sello del gremio (repone ofertas de un aldeano) |
| Monje | Golpes a mano vacía | Puños de hierro (+daño desarmado) | Palma de chi (golpe y empujón) | Esquiva (evita ataques) | Meditación (regeneración, resistencia y energía) | Vendas de puño (mano secundaria) |
| Elementalista | Hechizos elementales | Afinidad elemental (pasiva del elemento activo) | Proyectil elemental | Dominio elemental (pasivas de los otros elementos dominados) | Estallido elemental | Orbe elemental (cambia de elemento) |

### Chamán (`elementalist`)

Domina **hasta 3 de los 5 elementos base** (al nivel 1, 10 y 20). Se eligen en J → Elementos; cada 5 niveles del rol se gana **un cambio** para sustituir uno por otro. **Luz y Sombra** tienen casillas propias: una al nivel 40 y la otra al 50. Un toque de `G` (o el Orbe) pasa al siguiente elemento; **mantener `G`** abre la rueda para elegirlo.

**Afinidad (V103):** los elementos evolucionan con el uso. Con 150 puntos ganan una pasiva de combate (solo el elemento activo) y con 600 una
utilidad que funciona siempre: por ejemplo, Fuego funde a veces la mena y Rayo llama a la lluvia una vez al día (agachado, con el Orbe elemental).

**Técnica, Tótem, Forma y supremas (V103):** al nivel 40, la Técnica elemental lanza Supernova, Océano, Huracán, Tormenta, Gea, Sol o Vacío según el
elemento activo (a nivel 3). El Tótem, la Forma y la Guarda también cambian con el elemento. La definitiva pasa a ser Desintegración (Tierra + Fuego +
Viento), Diluvio celeste (Agua + Rayo + Viento) o Dualidad (Luz + Sombra) si esos elementos están a nivel 2. Cifras en `docs/V103_CHAMAN_ELEMENTOS.md` §11.

**Mezcla al vuelo (V103):** una activa elemental deja su elemento cargado 4 s (más con «Cambio de marea»). Si cambias de elemento y lanzas Proyectil, Estallido, Ráfaga o Lanza dentro de esa ventana, sale como la fusión de los dos y gasta la carga. Aura, Muro y Tótem solo cargan.

`r` es el rango del nodo.

| Elemento | Proyectil | Estallido | Pasiva |
|---|---|---|---|
| Fuego | Daño + quemadura | Quema en área | Resistencia al fuego |
| Agua | Daño que te cura | Cura a los aliados y empuja | Respiración acuática (+ nado rápido desde el rango 2) |
| Viento | Gran empuje | Empuje + levitación; te da Velocidad | +3 bloques de caída segura/rango |
| Rayo | Daño en cadena a r enemigos | Rayos (solo visuales) sobre 1+r enemigos | +3 % de velocidad/rango |
| Tierra | Lanza al objetivo por los aires | Lanza y ralentiza en área | +1 de armadura/rango |
| Luz | Daño (×2 a no muertos) y Brillo | Daña (×2 a no muertos) y cura a los aliados | Inmune a Ceguera y Oscuridad |
| Sombra | Daño + Descomposición y Ceguera | Debilita y ciega en área; te vuelve invisible | Visión nocturna en la oscuridad |

| Fusión | Pareja | Efecto (× daño de la activa) |
|---|---|---|
| Magma | Fuego + Tierra | ×1, quema y deja un charco que daña 3 veces |
| Caldera | Fuego + Agua | ×0,8 y nube de vapor: ceguera y lentitud |
| Incendio | Fuego + Viento | ×1, quema 5 s y se propaga a 3 enemigos a mitad de daño |
| Plasma | Fuego + Rayo | ×1,6 al más cercano, ×0,75 al resto |
| Hielo | Agua + Viento | ×1, congela y Lentitud IV 3 s |
| Madera | Agua + Tierra | ×0,8, inmoviliza 2 s y te cura 2+r |
| Descarga | Agua + Rayo | ×1 y salta a 3 enemigos al 60 %; ×1,3 a los mojados |
| Avalancha | Viento + Tierra | ×1, arrastra hacia delante y ralentiza 2 s |
| Tempestad | Viento + Rayo | ×0,8 y rayos en la zona durante 3 s |
| Imán | Tierra + Rayo | ×0,9 y junta a los enemigos en un punto |
| Llama sagrada | Luz + Fuego | ×1 (×2 a no muertos) y quema 5 s |
| Agua bendita | Luz + Agua | ×0,8; os cura 2+r a ti y a los aliados a 6 bloques y quita los efectos negativos |
| Fosa | Sombra + Tierra | ×1 y zona que hunde (también a los que vuelan) y ralentiza 4 s |
| Susurro | Sombra + Viento | ×0,9; los enemigos huyen 2 s (los jefes no) y te vuelves invisible 3 s |

**Ventaja:** Fuego > Viento > Rayo > Tierra > Agua > Fuego: +20 % contra el débil y −15 % contra el fuerte. El elemento de cada criatura sale de las etiquetas `data/aptitudes/tags/entity_type/element_*`, ampliables con un paquete de datos; las demás son neutras, igual que Luz y Sombra. Una fusión usa la media de sus dos bases.

**Mundos anteriores:** Magma pasa a Fuego, Hielo a Agua, Planta a Tierra y Vacío a Sombra; Veneno, Cristal, Sonido y los repetidos dejan la casilla libre. Luz y Sombra se conservan si el nivel del rol lo permite (40 y 50).

### Nigromante: esbirros

- Hasta **4 esbirros** a la vez, durante 45 s. Al superar el máximo, desaparece el más antiguo.
- **Escalan con el nivel** de Nigromante: +0,6 de vida, +0,15 de daño y +0,25 de armadura por nivel.
- Llevan casco (no arden al sol), no recogen ni sueltan objetos y no dan experiencia.
- **Nunca atacan a jugadores** ni a otras invocaciones. Tampoco a aldeanos ni animales: solo a monstruos o a mobs que estén atacando.
- Persiguen a quien ataca a su dueño, o al hostil más cercano. Si se alejan más de 28 bloques, se teletransportan junto al dueño.
- Desaparecen si el dueño se desconecta o al reiniciar el servidor.

Los valores exactos por rango aparecen en el tooltip de cada nodo (pantalla de roles) y están en `Abilities.java` y `RolePassives.java`.

**Recetas** (14 ítems; las texturas son placeholder de 16×16 generadas por código, en `assets/aptitudes/textures/item/`):

| Ítem | Receta |
|---|---|
| Hacha de bersérker | `III / ISI / ·S·` (I = lingote de hierro, S = palo) |
| Bastón arcano | `·LA / ·SL / S··` (L = lapislázuli, A = fragmento de amatista) |
| Daga | `I / S` |
| Saquito de hierbas (×2) | Sin forma: cuero + 2 flores pequeñas + semillas de trigo |
| Llave inglesa | `I·I / ·I· / ·I·` |
| Pistola de plasma | `RGR / III / I··` (R = redstone, G = polvo de piedra luminosa) |
| Lanza | `··I / ·S· / S··` |
| Katana | `··I / ·I· / NS·` (N = pepita de oro) |
| Martillo sagrado | `GIG / GSG / ·S·` (G = lingote de oro) |
| Tomo nigromántico | `BSB / BKB / BRB` (B = hueso, S = arena de almas, K = libro, R = carne podrida) |
| Cayado de roble | `·LB / ·SL / S··` (L = hojas, B = polvo de hueso) |
| Sello del gremio | `·G· / GEG / ·G·` (E = esmeralda) |
| Vendas de puño | `WLW` (W = lana, L = cuero) |
| Orbe elemental | `BAM / LEP / SIG` (polvo de blaze, amatista, crema de magma, lapislázuli, perla de ender, fragmento de prismarina, bola de nieve, saco de tinta, polvo de piedra luminosa) |

## Evolución de roles

| Nivel de evolución | Requisitos | Efecto |
|---|---|---|
| **Maestro** | Nivel 20 + prueba del rol + **Emblema de maestría** (se consume) | +1 al rango efectivo de todos los nodos (pueden superar el rango 3) y nuevo título |
| **Definitivo** | Ser Maestro, nivel 30, haber derrotado al **Wither, al Dragón o al Warden** con el rol activo (cuenta a menos de 96 bloques) + **Núcleo definitivo** | +2 al rango efectivo, título y **habilidad definitiva** (tecla `R`; 80 de energía; 3 min de espera) |

Se evoluciona con el botón **Evolucionar** de la pantalla de roles (su tooltip muestra los requisitos con ✔/✘) o con `/roles evolve <rol>`. Si los dos roles activos son Definitivos, `R` usa la definitiva del principal.

| Rol | Maestro | Definitivo | Prueba de Maestro | Habilidad definitiva |
|---|---|---|---|---|
| Bersérker | Señor de la Guerra | Avatar de la Ira | 150 muertes con hacha | Ira imparable: 8 s sin poder morir, Fuerza II, Velocidad II |
| Mago | Archimago | Soberano Arcano | 300 usos de habilidades | Singularidad: agujero negro que atrae y daña durante 5 s |
| Asesino | Maestro de las Sombras | Segador Silencioso | 150 muertes con daga | Ejecución sombría: salta tras 5 enemigos; mata a los que tienen menos del 30 % de vida |
| Herbolista | Alquimista Verde | Guardián del Edén | 500 cosechas | Jardín del Edén: zona de regeneración y purificación |
| Ingeniero | Maestro Ingeniero | Arquitecto del Mañana | 200 usos de habilidades | Bombardeo orbital: 12 impactos que solo dañan a enemigos |
| Lancero | Lancero Real | Lanza del Cielo | 150 muertes con lanza o tridente | Lanza celestial: salto y caída con onda de choque |
| Espadachín | Maestro de la Espada | Santo de la Espada | 150 muertes con espada | Mil cortes: 15 tajos en 3 s |
| Paladín | Cruzado | Rey Eterno | 150 no-muertos | Reino eterno: zona donde los aliados no pueden morir |
| Nigromante | **Noble de Sangre** | **Progenitor Carmesí** | 250 almas (muertes cercanas) | Marea carmesí: drenaje en área + ejército completo y enfurecido |
| Druida | Archidruida | Espíritu del Bosque | 300 acciones (plantar, criar, abonar) | Furia de la naturaleza: 3 lobos espirituales + raíces |
| Mercader | Magnate | Señor de la Fortuna | 200 comercios | Casino de la fortuna: ruleta con 6 resultados ponderados |
| Monje | Gran Maestro | Iluminado | 150 muertes a puño | Nirvana: 10 s intocable por criaturas |
| Elementalista | Archimago Elemental | Señor de los Elementos | 300 usos de habilidades | Convergencia elemental: estallido de todos tus elementos, o una suprema |

### Artes de sangre (Nigromante)

Las artes de sangre se integran en la evolución del Nigromante (Nigromante → Noble de Sangre → Progenitor Carmesí):

- **Magia de sangre (Maestro):** si te falta energía para una habilidad del Nigromante, pagas la diferencia con vida (1 de vida por cada 10 de energía; no permite bajar de 2 de vida).
- **Sangrado (Maestro):** tus ataques aplican Descomposición I durante 3 s.
- **Inmortalidad carmesí (Definitivo):** una vez cada 5 minutos, un golpe mortal te deja con la mitad de la vida y Resistencia IV breve.

**Recetas de evolución:** Emblema de maestría `GDG / DED / GDG` (oro, diamante, bloque de esmeralda) · Núcleo definitivo `EBE / DND / EBE` (fragmento de eco, aliento de dragón, bloque de diamante, estrella del Nether).

## Cambios de equilibrio y diseño (tras la primera prueba)

**Idioma.** Además de `es_es` se incluyen `es_mx`, `es_ar`, `es_cl`, `es_ec`, `es_uy` y `es_ve`. Minecraft busca el archivo exacto del idioma elegido y, si no lo encuentra, muestra el inglés.
La candidata de T8 incluye también portugués de Brasil, francés y alemán con todas las claves traducidas;
son traducciones iniciales pendientes de revisión visual y con hablantes nativos.

**Atributos más lentos.**
- **1 punto de atributo cada 3 niveles de alma** (`soulLevelsPerPoint`).
- Los niveles son más baratos: `1 + nivel/6` niveles de XP, con un máximo de 10.
- En la Hoguera, al preparar un punto, la pantalla calcula los niveles de alma necesarios y su coste.

**Afinidad de rol.** Cada rol tiene 2 atributos afines, marcados con ★ en la pantalla. Cada punto en ellos rinde **+50 %** si es tu rol principal y **+25 %** si es el secundario.

| Rol | Afines | Rol | Afines |
|---|---|---|---|
| Bersérker | Fuerza, Vigor | Paladín | Fe, Aguante |
| Mago | Mente, Inteligencia | Nigromante | Inteligencia, Mente |
| Asesino | Destreza, Suerte | Druida | Fe, Mente |
| Herbolista | Fe, Vigor | Mercader | Suerte, Mente |
| Ingeniero | Aguante, Inteligencia | Monje | Destreza, Vigor |
| Lancero | Fuerza, Aguante | Elementalista | Inteligencia, Fe |
| Espadachín | Destreza, Fuerza | Cambiaformas | Destreza, Mente |

**Habilidades por uso = pasivas defensivas.** Cada habilidad da varias bonificaciones que crecen con su nivel (valores al nivel 50):

| Habilidad | Pasivas |
|---|---|
| Minería | +100 % de velocidad de picado, **+5 de armadura** |
| Excavación | +100 % con pala, **+50 % de resistencia al empuje** |
| Tala | +100 % con hacha, **+10 de vida máxima** |
| Agricultura | 50 % de cosecha doble, +2 de suerte |
| Combate | +50 % de daño cuerpo a cuerpo |
| Tiro con arco | +75 % de daño de flechas |
| Defensa | **+3 de armadura, +5 de dureza, +50 % de resistencia a explosiones** |
| Agilidad | +10 % de velocidad, +3 bloques de caída segura |
| Pesca | +1 de suerte, 20 % de captura doble |
| Encantamiento | 50 % de reembolso de nivel (100 % con el hito 50), +20 de maná máximo |

La pestaña *Habilidades* muestra las 10 como tarjetas animadas (5 filas × 2): barra de XP que se llena, brillo dorado si subieron de nivel desde la última vez, resumen de pasivas en una línea y ficha completa (pasivas e hitos) al pasar el ratón.

**Sendas excluyentes.** Cada rol tiene **3 sendas** y desde la v46 solo puedes seguir **una**: al aprender un nodo de una senda, las otras quedan bloqueadas; para cambiar hay que reiniciar el árbol. Cada senda tiene 7 escalones (niveles 10, 14, 20, 26, una bifurcación de dos ramas en el 32 y 40, más la piedra angular del nivel 50) y se ve en la sección «Sendas» del árbol unificado de la pantalla de roles (J). Cada nodo aplica un efecto: robo de vida, crítico, ejecución, espinas, reducción de daño, esquiva, regeneración de vida o de maná, carga de recurso, efectos al golpear (veneno, lentitud, fuego, descomposición), poder de esbirros, antiempuje, velocidad, vida, velocidad de ataque o suerte.

Los 480 iconos propios de S1/S2/S3/S4/S5x/S5y/S6/S7 están generados en `assets/aptitudes/textures/gui/node/` con
`tools/textures/gen_node_icons.py` (Pillow; `--preview` y `--check`). S1–S3 usan los efectos de `paths(...)`
y un marco de esquinas, más sencillo que S4. Los 60 S7 tienen emblema morado con
borde dorado, franja de senda y un glifo de las 10 plantillas. La clase de cliente `NodeIconRenderer` dibuja
el PNG o el objeto actual si falta (también S7); la caché se vacía al recargar recursos. El árbol unificado
usa este dibujado; la cuadrícula de `RolesScreen` también lo usa para S1–S3, manteniendo su distribución (T1).

| Rol | Senda A | Senda B |
|---|---|---|
| Bersérker | Carnicero (robo de vida, crítico, ejecución) | Coloso (espinas, antiempuje, reducción) |
| Mago | Piromante (crítico, quemar, ejecución) | Erudito (maná, recurso, reducción) |
| Asesino | Verdugo (crítico, ejecución, veneno) | Fantasma (esquiva, velocidad, lentitud) |
| Herbolista | Sanador (regeneración, vida, reducción) | Envenenador (veneno, lentitud, ejecución) |
| Ingeniero | Artillero (crítico, ejecución, maná) | Acorazado (reducción, antiempuje, vida) |
| Lancero | Dragón (crítico, velocidad, lentitud) | Falange (espinas, antiempuje, reducción) |
| Espadachín | Duelista (esquiva, crítico, vel. de ataque) | Kensei (robo de vida, ejecución, lentitud) |
| Paladín | Templario (ejecución, robo de vida, quemar) | Guardián (reducción, espinas, regeneración) |
| Nigromante | Señor de esbirros (esbirros, recurso, maná) | Hematomante (robo de vida, descomposición, vida) |
| Druida | Guardián salvaje (vida, reducción, regeneración) | Cazador lunar (crítico, velocidad, veneno) |
| Mercader | Tesorero (recurso, maná, suerte) | Mercenario (crítico, robo de vida, ejecución) |
| Monje | Puño de hierro (crítico, vel. de ataque, lentitud) | Loto (esquiva, regeneración, maná) |
| Elementalista | Catalizador (crítico, ejecución, quemar) | Conductor (maná, recurso, reducción) |
| Cambiaformas | Depredador (crítico, robo de vida, velocidad) | Mimo (esquiva, recurso, maná) |

**HUD nuevo, junto a la hotbar** (tecla `O` para ocultarlo):
- **A la derecha**, las habilidades `V B · N M · Z R · H`. Cada una muestra su **propio icono**, la tecla encima, el coste de maná, el enfriamiento (barrido y segundos) y un candado si no está aprendida. Se tiñe de azul si falta maná y lleva un marco dorado parpadeante si tu recurso la va a potenciar.
- **A la izquierda**, la barra de Maná con su número y las barras de los recursos de rol con su nombre.
- En pantallas estrechas, la barra de habilidades sube por encima de la hotbar.

## Maná y recursos de rol

**Maná:** es el recurso común que gastan todas las habilidades (antes "energía"). Lo aumentan Mente, Afinidad arcana, Batería y los entrenamientos de maná.

**Recurso de rol:** cada rol tiene uno propio (0-100). Se carga con **toda la XP de ese rol** y, en algunos roles, por otras vías:

| Rol | Recurso | Carga extra | Se disipa |
|---|---|---|---|
| Bersérker | Furia | Recibir golpes (×3) | Sí |
| Mago | Concentración | +2/s mientras no te hieren | No |
| Asesino | Combo | — | Sí |
| Herbolista | Savia | — | No |
| Ingeniero | Carga | — | No |
| Lancero | Impulso | +3/s esprintando | Sí |
| Espadachín | Ritmo | — | Sí |
| Paladín | Devoción | Recibir golpes | No |
| Nigromante | Sangre | +5 por cada muerte cercana | No |
| Druida | Verdor | +1/s en bosques | No |
| Mercader | Oro | — | No |
| Monje | Chi | +4/s meditando (agachado e inmóvil) | Sí |
| Elementalista | Resonancia | — | No |
| Cambiaformas | Esencia | +2/s transformado | No |

**Potenciar:** al usar una habilidad del rol con el recurso a **50 o más**, se gastan 50 y la habilidad sale **potenciada (+1 rango)**. Funciona también con la característica y la definitiva. En el HUD, la barra se recuadra en blanco cuando está lista. Los recursos "de combate" se disipan 4 por segundo tras 5 s sin cargarlos.

## Árbol de 9 nodos por rol

A los 4 nodos propios de cada rol se suman 5:

| Nodo | Nivel | Efecto por rango |
|---|---|---|
| Entrenamiento I y II | 5 y 15 | Bonificación de estadística temática (vida, daño, maná, velocidad…) |
| Presteza | 6 | −10 % de enfriamiento en las activas del rol |
| Eficiencia | 10 | −10 % de maná en las activas del rol |
| Maestría | 18 | +1 rango efectivo en las activas del rol |

**Puntos de rol:** `1 + nivel × 2 / 3`, es decir, 21 al nivel 30 para 27 rangos posibles, así que hay que elegir. El rango efectivo de una activa (rango + evolución + Maestría + potenciar) se limita a 6.

**En el grafo:**
- Entrenamientos debajo de las pasivas.
- Presteza y Eficiencia debajo de las activas.
- Maestría junto a la activa B.

**HUD opcional:** la tecla `O` lo muestra u oculta, y la preferencia se guarda en `config/aptitudes-client.json`.

## Interfaz

- **Estilo:** todas las pantallas comparten un estilo oscuro con cabeceras doradas (`UiStyle`). Se pasa de una a otra con pestañas o con `Tab` / `Mayús+Tab`.
- **Atributos (`K`):** los puntos se **preparan** (‹ ›, o ←→ con el teclado; Mayús = ×5) y la columna *Estadísticas base* muestra `actual → nuevo` antes de confirmar. Los valores se miden en el servidor (equipo, efectos y otros mods incluidos, también el daño de ataque) y la vista previa usa la fórmula real de Minecraft. Los puntos se aplican con **Confirmar** y se descartan con **Reiniciar**.
- **Roles (`J`):**
  - A la izquierda, pestañas de **categoría**, los roles de esa categoría y la ficha del rol.
  - A la derecha, el **árbol como grafo**: el núcleo en el centro, las pasivas a la izquierda, las activas a la derecha, y la característica y la definitiva arriba. La forma del marco indica el tipo de nodo.
  - Clic en un nodo → descripción, rango, coste y botón **Mejorar**.
  - El Elementalista y el Cambiaformas tienen además una vista de elementos o de formas.
- **Únicas (`U`):** 16 tarjetas con el dueño de cada una (o *Libre*), tu progreso en cada gesta y sus efectos.
- **HUD:** energía, ranuras `V B N M`, después `Z` (característica) y `R` (definitiva), y `H` (única). Las ranuras especiales solo aparecen cuando se tienen.

## Categorías de roles

| Categoría | Roles |
|---|---|
| Marcial | Bersérker, Lancero, Espadachín, Monje |
| Arcana | Mago, Nigromante, Elementalista |
| Sombra | Asesino, Cambiaformas |
| Guardianes | Herbolista, Paladín, Druida |
| Oficios | Ingeniero, Mercader |

**Sinergia:** si el principal y el secundario son de la **misma** categoría, obtienes *Especialización* (+15 % de XP de rol). Si son de categorías **distintas**, obtienes *Versatilidad* (+15 de energía máxima).

## Habilidades características (Maestro, tecla `Z`)

| Rol | Característica |
|---|---|
| Paladín | **Bastión sagrado**: 10 s sin recibir ningún daño, +50 de energía, vida extra III, Absorción III, Resistencia II y curación total |
| Bersérker | **Grito del Juicio**: los mobs a 8 bloques pierden la mitad de su vida actual; tú, Fuerza III y Velocidad II |
| Nigromante | **Ejército de sangre**: 4 esbirros con Fuerza II y Resistencia II. Pasiva de Maestro: esbirros más resistentes (+50 % de vida, Resistencia) y su daño te cura un 25 % |
| Druida | **Renacer del bosque** (pasiva): al morir revives como con un tótem, una vez cada 5 minutos |
| Mercader | **Señor del mercado** (pasiva): Héroe de la aldea V permanente y Suerte |
| Monje | **Bendición del maestro**: cura totalmente a los aliados a 10 bloques y les da Fuerza, Velocidad, Resistencia y Regeneración II |
| Elementalista | **Bastión elemental**: muro temporal de tu elemento principal y su dominio durante 10 s |
| Ingeniero | **Baliza táctica**: el primer uso fija un punto de TP; el segundo te lleva allí con blindaje (Absorción IV + Resistencia II) |
| Mago | **Lluvia de meteoros**: 8 impactos (no rompen bloques) |
| Asesino | **Marca de muerte**: el objetivo recibe el triple de tu daño durante 10 s |
| Herbolista | **Elixir de vida**: purifica a los aliados y les da Regeneración III y vida extra |
| Lancero | **Carga imparable**: 3 s de embestidas siendo intocable |
| Espadachín | **Corte dimensional**: tajo de 14 bloques que hace 20 de daño a todos |
| Cambiaformas | **Caos de formas** (troll): los jugadores cercanos se convierten en gallinas durante 10 s |

## Cambiaformas

- **Formas:** Creeper, Enderman, Araña, Blaze, Murciélago, Slime, Gallina, Gólem de hierro y Bruja se desbloquean **derrotándolos** (entre 3 y 10 veces). El Aldeano se desbloquea con el nivel 5 de Cambiaformas y el Warden solo con la definitiva.
- **Usar las formas:** se elige la forma en la pantalla de roles (vista *Formas*). **Transformarse** la activa o desactiva, y gasta energía mientras dura. **Poder de la forma** usa la habilidad del mob.
- **Visibilidad:** los demás jugadores **te ven como el mob**, sin tu nombre encima. La invisibilidad también oculta el disfraz.
- **Bromista:** con rango 1 los monstruos te ignoran si pareces uno de ellos; con rango 2 emites los sonidos del mob.
- **Trolleo sin límites:** la explosión del Creeper rompe bloques (`morphExplosionsBreakBlocks`, activado por defecto) y la Forma primordial (Warden) aplica Oscuridad a los jugadores cercanos.
- **Colisión:** desde la v26 la caja de colisión y la altura de los ojos cambian según la forma (ver «Resuelta en la v26» más abajo). **Limitación:** solo ven la transformación los clientes que tienen el mod.

## Habilidades únicas

**Reglas:**
- Cada habilidad existe **una sola vez en el servidor** y cada jugador puede tener **una**.
- La obtiene el **primero** en completar su gesta, y se anuncia a todo el servidor.
- Pensado para un servidor entre amigos: **por defecto nunca se liberan** (`uniqueReleaseAfterDays = 0`). Si se pone un número de días, una habilidad cuyo dueño no se conecte en ese tiempo vuelve a quedar libre.
- El registro de dueños se guarda en el mundo (`data/aptitudes_unique.dat`).

| Habilidad | Gesta | Pasiva / Activa |
|---|---|---|
| Rueda de la Adaptación | Recibir 12 tipos de daño distintos | Resistencia creciente al tipo de daño repetido / inmunidad al último tipo |
| Corona de la Codicia | Llevar 32 bloques de esmeralda | Esmeraldas al matar / robar efectos beneficiosos |
| Archivo del Vacío | 6 roles a nivel 10 | Memoriza la última habilidad usada cerca / la lanza |
| Plaga Fúngica | 50 muertes sobre micelio | Golpes infecciosos / nube de esporas |
| Parásito | 20 muertes con ≤3 corazones | Robo de vida / drenaje invisible |
| Fuego del Averno | 600 s en lava | Inmune al fuego / nova infernal |
| Rey Elegido | Derrotar al Wither y al Dragón | +4 corazones y aura / Decreto real |
| Señor del Espacio-Tiempo | 200 perlas de Ender | Historial / retroceder 5 s |
| Dominio de la Negación | 50 cubos de leche | Inmune a efectos negativos / zona que impide a otros usar habilidades |
| Genetista | 200 animales criados | Crecimiento ×10 / mutar animales |
| Espejo Perfecto | Desbloquear las 10 formas | Copiar a cualquier mob durante 30 s |
| Explotador | Minería nivel 40 | Mineral doble / botín doble |
| Pendragón | Espadachín o Paladín Definitivo | +4 de armadura y +10 % de daño con espada / Excalibur |
| Señor de los Cielos | 100 km en élitros | Sin daño de caída / 12 s de vuelo |
| Quietud Eterna | 30 min agachado | Resistencia quieto / detener el tiempo 5 s |
| Heraldo de la Muerte | Morir 50 veces | Los no-muertos no atacan / sentencia (50 % de la vida) |

Comandos: `/unique` (lista) · `/unique admin give <jugador> <habilidad>` · `/unique admin revoke <habilidad>`.

## v14: grimorio, elementos y fusiones, armas de evolución y efectos de impacto

- **Grimorio de Aptitudes** (libro + pepita de oro; se regala al entrar): guía con 22 capítulos desde T3.
  Incluye «Sendas y piedras angulares», con las diez plantillas y sus valores por defecto, «Logros» y
  «Eventos del mundo» actualizado. Los cuerpos se ajustan al ancho y se desplazan con la rueda.
- **Elementalista** (sustituido en V103): 14 elementos (nuevos: Luz, Vacío, Veneno, Cristal, Sonido) y 10 **fusiones**
  (Tormenta ígnea, Electrocución, Ventisca, Erupción, Plaga, Eclipse, Singularidad cristalina,
  Resonancia, Prisma, Choque térmico) que se añaden al Estallido si dominas los dos elementos.
- **Armas de evolución**: al evolucionar a Maestro recibes un arma nueva del rol (hoja de diamante o foco
  mágico); desde la v74 el Definitivo ya no entrega arma. Aparece en la fila superior del árbol; si la
  pierdes, botón **Reclamar**.
- **Efectos**: estallidos del color del rol al impactar con habilidades, disparos y armas de rol.

## v13: élites, campeones y accesorios

### Élites y campeones
- **Élite** (5 % de los monstruos, `eliteChance` en la config): 1-2 modificadores, ×2 de vida,
  nombre visible. Suelta Fragmentos de alma, **Esencia de élite** (50 %) y más XP.
- **Campeón** (10 % de las élites, y siempre uno en la azotea de cada torre): 3 modificadores,
  ×4 de vida y **barra de jefe**. Suelta un **Corazón de campeón**, esencias y, a veces, una Plantilla de ascensión; se anuncia en el chat quién lo derrota.
- Modificadores: Veloz, Blindado, Vampírico, Brutal, Regenerante, Explosivo (sin romper bloques),
  Gélido, Escurridizo (se teletransporta al recibir golpes) y Gigante.

### Accesorios (tecla **Y**)
2 ranuras de anillo y 1 de amuleto; se conservan al morir.

| Anillo | Efecto | Amuleto | Efecto |
|---|---|---|---|
| Fuerza | +1,5 de daño | Guardián | +3 de armadura |
| Vitalidad | +4 de vida | Fénix | te salva de la muerte (cada 10 min) |
| Celeridad | +8 % velocidad | Arcano | −10 % enfriamientos |
| Maná | +30 de maná | Arboleda | regeneración fuera de combate |
| Vampiro | robo de vida 5 % | Trofeo del cazador | +25 % de daño a élites |
| Fortuna | +2 de suerte | | |

Recetas: anillo = 4 pepitas de oro + gema + Esencia de élite; amuleto = cuerda + Esencia + gema
(el del Fénix usa un Corazón de campeón). También aparecen en los cofres de las torres.

## v12: legendarias en el árbol, estructuras y aldeano de gremio

### Habilidades legendarias (antes "únicas")
Cada rol tiene un **nodo legendario** al final de su árbol (fila 6, centro; nivel 25, exige la
mecánica). Se aprende con 1 punto y se activa con **H**. Sin límite por servidor ni gestas.
Si tienes las dos, cuenta la del rol principal.

| Rol | Legendaria | Rol | Legendaria |
|---|---|---|---|
| Bersérker | Rueda de la Adaptación | Mercader | Corona de la Codicia |
| Mago | Archivo del Vacío | Herbolista | Plaga Fúngica |
| Asesino | Parásito | Brujo | Fuego del Averno |
| Paladín | Rey Elegido | Ingeniero | Señor del Espacio-Tiempo |
| Bardo | Dominio de la Negación | Domador | Genetista |
| Cambiaformas | Espejo Perfecto | Cazador | Explotador |
| Espadachín | Pendragón | Elementalista | Señor de los Cielos |
| Monje | Quietud Eterna | Nigromante | Heraldo de la Muerte |
| Lancero | **Atravesacielos** (nueva) | Druida | **Árbol del Mundo** (nueva) |
| Mago pistolero | **La Última Bala** (nueva) | Invocador de armas | **Puerta del Arsenal** (nueva) |

`/unique give <jugador> <legendaria>` concede el nodo; la pantalla de Únicas desaparece.

### Estructuras (Overworld)
| Estructura | Rareza (1 de cada N chunks) | Contenido |
|---|---|---|
| Torre en ruinas | 240 | Patio roto, sótano, 5 pisos y Centinela; generadores zombi/esqueleto y araña/esqueleto en los pisos 2 y 3; cofre oculto y botín de azotea |
| Santuario de Hoguera | 150 | Hoguera encendida, cofre con fragmentos, frascos y a veces una Ofrenda |
| Campamento | 200 | Cuatro formas y siete tipos: cazadores, brujos, bandidos, mercaderes asaltados, desertores, cultistas del Velo y buscadores de reliquias; alarma y botín temático |

Los campamentos nuevos tienen tres accesos y se organizan alrededor de una plaza, una vigía,
un camino entre carros o dos bancales. Busca el puesto de trabajo del grupo. Además del cofre
visible hay un alijo bajo un bloque que destaca entre los materiales del puesto. Al verte, el
capitán o un centinela puede alertar a sus compañeros. El contrato de limpieza se completa
al derrotar al capitán del tipo indicado.

Las tablas de botín están en `data/aptitudes/loot_table/chests/` y la rareza en
`data/aptitudes/worldgen/placed_feature/` (editables con un datapack).

### Aldeano de gremio
Fabrica una **Mesa del gremio** en una mesa de trabajo y colócala junto a un aldeano sin profesión.
Usa la cuadrícula de la Mesa del gremio, separada del resultado y del inventario, para las demás
recetas de fabricación de Aptitudes, incluidas
la Hoguera y el Grimorio. El grimorio muestra la estación de cada receta.
Vende Fragmentos de alma, frascos de Estus y Éter, materiales de rol, **Vales de armería**
(dan una pieza del set de tu rol principal, primero las que te faltan), Ofrendas de renacimiento,
Emblemas de maestría y Núcleos definitivos.

## v11: 6 roles nuevos, árbol rediseñado y barras nuevas

### Roles nuevos (20 en total, 4 por categoría)
| Rol | Categoría | Ítem | Mecánica | Activas |
|---|---|---|---|---|
| Mago pistolero | Arcana | Revólver arcano | Tambor arcano (6.ª bala explosiva) | Disparo arcano, Vaciar el tambor, Rebote, Ojo de la muerte |
| Invocador de armas | Oficio | Sello de armas | Arsenal flotante (espadas que orbitan) | Andanada de espadas, Lluvia de espadas, Espadón espectral, Prisión de espadas |
| Cazador | Sombras | Cuchillo de caza | La cacería (presa acumulada) | Marca del cazador, Trampa, Lluvia de flechas, Ataque del halcón |
| Bardo | Guardianes | Laúd | Crescendo (4 notas → final) | Canción del valor, Disonancia, Balada protectora, Réquiem |
| Brujo | Sombras | Talismán maldito | Corrupción (vida → daño mágico) | Maldición de agonía, Rayo del abismo, Invocar diablillos, Condena |
| Domador | Oficio | Silbato del domador | Compañero (bonus si tu mascota ataca) | ¡A por él!, Vínculo vital, Estampida, Rugido alfa |

Cada uno tiene 23 nodos, 3 Sendas, característica, definitiva, recurso propio, set de armadura con
bonificación y prueba de evolución. XP: Cazador con flechas y cuchillo; Domador con el daño de sus
mascotas; Bardo con el Laúd; el resto con su ítem y sus habilidades.

### Árbol
Tres zonas (Pasivas · Sendas · Activas), conectores en ángulo recto, núcleo/característica/definitiva
arriba en el centro y el nombre de cada senda sobre su columna. Las líneas se iluminan en dorado
al aprender y en gris claro cuando el nodo ya está disponible.

### Barras
Icono pixel art + barra redondeada con degradado y brillo, valor dentro de la barra; la vida late en
rojo con menos del 25 %; los recursos de rol parpadean cuando pueden potenciar una habilidad.

## Animaciones de lanzamiento (v54)

Las habilidades dibujan un remate 3D breve según la categoría del rol. Usa **F5** para ver la forma
completa y **Mayús + O → Animaciones 3D** para ocultarla. La opción se aplica a los lanzamientos
propios y a los que ves de otros jugadores.

## Atlas de talentos (v53)

Pulsa **J** para elegir un rol. La cabecera muestra su sello, nivel y puntos disponibles.
Cada rol tiene una paleta y un emblema grabado que también aparecen en Sendas.
**Talentos** muestra los nodos base y sus requisitos. **Sendas** reúne los siete escalones,
la bifurcación y la piedra angular de cada opción. **Maestro** y **Definitivo** muestran
sus propios talentos, habilidad y arma. Selecciona un nodo para consultar el rango y lo que
falta para desbloquearlo. Pasa el cursor sobre la ficha para leer el detalle completo.

Arrastra el lienzo para moverlo, usa la rueda para acercar y pulsa **C** para centrarlo. En una
ventana baja puedes desplazar la pantalla con **RePág/AvPág** o con la rueda fuera del lienzo.

## Cambios v10 (tras la prueba de la v8)

- **Textos**: las etiquetas largas se recortan con "…" en lugar de pisar los valores; nivel y puntos
  del rol en dos líneas; columna de estadísticas más ancha.
- **Árbol**: se arrastra con el ratón (clic en vacío o botón derecho), la rueda acerca/aleja y `C` lo
  centra. La ventana crece con la pantalla (hasta 760×480).
- **Cambio de rol**: ya no hay espera de 30 min. Ocupar una ranura vacía o intercambiar principal y
  secundario es gratis; **sustituir** un rol exige quemar una **Ofrenda de renacimiento** en una Hoguera
  (clic derecho con ella en la mano). Receta: 3 Fragmentos de alma + lingote de oro + vela.
  `roleChangeRequiresRitual` en `config/aptitudes.json` lo desactiva.
- **Mago arcano**: sin fuego ni hielo. Proyectil arcano, Distorsión temporal, Lluvia rúnica
  (característica) y Senda Arcanista (crítico, ejecución, marchitar).
- **HUD**. La barra de habilidades usa los mismos iconos que el árbol. Las mecánicas de rol y las
  piedras angulares ocupan filas separadas. Los marcos señalan el rol y destellan al recargarse.
  Abre **Mayús + O** para arrastrar la barra, elegir una escala entre 50 y 200 % o cambiar qué
  elementos se muestran. La barra se reduce automáticamente si la ventana es demasiado estrecha.
  Las barras estilo Souls muestran vida, absorción, maná, aguante y recursos de rol.

## Árbol ramificado y mecánicas de rol (v9, fase 1)

### Árbol con requisitos (23 nodos por rol)
```
fila 0:          [Pasiva A]       [MECÁNICA]        [Activa A]
fila 1:  [Entr.1]      [Pasiva B]           [Presteza]     [Activa B]
fila 2:      [Reactiva 1]  [A1]  [B1]  [C1]   [Eficiencia]
fila 3:  [Entr.2]          [A2]  [B2]  [C2]                [Activa C]
fila 4:      [Reactiva 2]  [A3]  [B3]  [C3]   [Maestría]
fila 5:                                                    [Activa D]
```
- Cada nodo exige al menos 1 rango de su padre (línea en el árbol).
- **3 Sendas** por rol que nacen de la mecánica; desde la v46 solo puedes seguir **una** (son exclusivas).
- Puntos de árbol: 1 + 3 cada 3 niveles (31 al nivel 30) para 69 rangos posibles.

### 4 activas por rol, 2 equipadas
Cada rol tiene 4 activas (A, B, C, D). En la ficha de una activa aprendida, los botones
**Ran. 1 / Ran. 2** la equipan en las teclas V/B (principal) o N/M (secundario).
En el árbol, el número en la esquina indica la ranura.

### Mecánica propia y pasivas reactivas
| Rol | Mecánica | Reactivas |
|---|---|---|
| Bersérker | Frenesí (golpes seguidos acumulan daño) | Inquebrantable, Carnicería |
| Mago | Cargas arcanas (hechizo gratis cada N) | Escudo de maná, Eco arcano |
| Asesino | Ritmo letal (3.er golpe = remate) | Huida en humo, Desvanecerse |
| Herbolista | Floración (quieto = regeneración en área) | Antídoto, Piel espinosa |
| Ingeniero | Sobrecarga (calor → modo potenciado) | Escudo automático, Reparación de campo |
| Lancero | Ímpetu (esprintar carga el golpe) | Afianzarse, Caída del dragontino |
| Espadachín | Kata (3.er golpe barre) | Reflejos, Ráfaga |
| Paladín | Luz sagrada (5 cargas → explosión) | Intercesión, Luz purificadora |
| Nigromante | Cosecha de almas | Escudo de hueso, Estallido de cadáver |
| Druida | Ciclo natural (día cura / noche daño) | Piel de corteza, Zarzas |
| Mercader | Interés compuesto (esmeraldas) | Seguro, Recompensa |
| Monje | Posturas Tigre / Grulla | Desviar, Paz interior |
| Elementalista | Reacción (cambiar de elemento potencia 5 s, espera de 12 s) | Guarda elemental (según el elemento activo), Muerte resonante |
| Cambiaformas | Instinto (transformado acumula daño) | Escurridizo, Devorar |

Activas nuevas: Salto demoledor, Torbellino, Nova de escarcha, Misiles arcanos, Abanico de cuchillas,
Shuriken, Lluvia sanadora, Nube de esporas, Garfio, Granada de pulso, Salto del dragón, Estocada
perforante, Iaido, Mil cortes, Consagración, Martillo de la justicia, Lanza de hueso, Sifón de almas,
Manada, Tormenta de espinas, Lanzamiento de moneda, Guardia dorada, Patada voladora, Cien puños,
Ráfaga elemental, Aura elemental, Abalanzarse, Aullido de la bestia.

### Hoja de ruta
- **Fase 2**: nuevos elementos (Luz, Vacío, Veneno, Cristal, Sonido) y fusiones entre elementos.
- **Fase 3**: armas mejoradas, accesorios, consumibles, materiales y enemigos élite/jefes.
- **Fase 4**: sinergias entre rol principal y secundario.

## Equipo, objetos y efectos visuales (v8)

### Armadura Ascendida
Un único set de 4 piezas, **mejora de la netherita**, que sustituye a las antiguas armaduras de rol. Se hace en la
**mesa de herrería**: **Plantilla de ascensión** + pieza de netherita + **Corazón de campeón** (una pieza cada vez).

| | Netherita | Ascendida |
|---|---|---|
| Defensa (casco/peto/grebas/botas) | 3/8/6/3 | 4/9/7/4 |
| Dureza | 3 | 4 |
| Resistencia al retroceso | 0,1 | 0,15 |

Con las cuatro piezas: −10 % de coste y esperas, +10 % de daño de habilidades (+4 % cuerpo a cuerpo) y el **aspecto de tu
rol principal** (un efecto distinto para cada uno de los 20 roles). La plantilla se consigue con el Vale de armería (aldeano del
gremio y contratos), en los cofres del Custodio, la cripta, las torres y los campamentos y, a veces, de campeones.

### Armas de rol
El ítem característico del rol gana +1 % de daño por nivel del rol, +10 % en Maestro y +20 % en Definitivo.

### Objetos de alma
| Objeto | Efecto | Obtención |
|---|---|---|
| Fragmento de alma | Material | 5 % de monstruos (+1 % por suerte), 4 de jefes, 1 eco → 2 |
| Frasco de Estus | 5 cargas: cura 8 + Regeneración | botella + 2 fragmentos + polvo de blaze + oro |
| Frasco de Éter | 5 cargas: 40 % de maná | botella + 2 fragmentos + lapislázuli + amatista |
| Pico/Pala de alma | Agachado: 3×3 | herramienta de diamante + 3 fragmentos |
| Hacha de alma | Agachado: tala el árbol (64) | idem |
| Azada de alma | Cosecha y replanta 3×3 | idem |

Los frascos se rellenan al descansar en una Hoguera.

### Hitos de habilidades (niveles 10/20/30/40/50)
Cada habilidad desbloquea 5 ventajas (visión nocturna minando, replantado, tala de árboles, críticos que
curan, flechas perforantes, Segunda oportunidad…). Se ven en la pantalla de habilidades (rombos dorados
y tooltip). Al subir de nivel: título en pantalla, círculo rúnico de partículas y aviso especial en los hitos.

### Efectos visuales
- Círculos rúnicos, espirales y ondas expansivas de color al lanzar habilidades.
- Destello de color en los bordes de la pantalla y temblor de cámara en características, definitivas y únicas.
- Números de daño flotantes (blanco, ámbar ≥ 8, rojo ≥ 15).
- Tarjetas de XP de habilidad en el lado derecho con barra de progreso.
- Se desactivan en `config/aptitudes-client.json` (`screenEffects`, `damageNumbers`) o en el servidor
  (`damageNumbers`, `levelUpTitles` en `config/aptitudes.json`).

## Comandos

| Comando | Permiso | Descripción |
|---|---|---|
| `/aptitudes` (alias `/skills`) | Todos | Resumen propio |
| `/aptitudes allocate <atributo> [cantidad]` | Todos | Asignar puntos |
| `/aptitudes respec` | Todos si `allowSelfRespec`; si no, solo OP | Devolver todos los puntos |
| `/aptitudes admin show <jugador>` | OP (2) | Ver el progreso de otro jugador |
| `/aptitudes admin setlevel <jugador> <habilidad> <nivel>` | OP | Fijar el nivel |
| `/aptitudes admin addxp <jugador> <habilidad> <cantidad>` | OP | Dar XP |
| `/aptitudes admin addpoints <jugador> <cantidad>` | OP | Puntos extra (admite valores negativos) |
| `/aptitudes admin respec <jugador>` / `reset <jugador>` | OP | Devolver los puntos / borrar todo el progreso |
| `/aptitudes admin reload` | OP | Recargar `config/aptitudes.json` y reaplicarla a todos los jugadores |
| `/roles` | Todos | Resumen de roles |
| `/roles primary <rol>` / `secondary <rol>` | Todos | Elegir roles (con el enfriamiento de cambio) |
| `/roles learn <nodo>` | Todos | Subir un rango |
| `/roles use <1-4>` | Todos | Usar la habilidad de una ranura (útil para macros) |
| `/roles respec <rol>` | Igual que `/aptitudes respec` | Devolver los puntos del árbol de un rol |
| `/roles admin setlevel\|addxp <jugador> <rol> <n>` | OP | Nivel / XP de rol |
| `/roles evolve <rol>` | Todos | Evolucionar a Maestro o Definitivo |
| `/roles admin settier <jugador> <rol> <0-2>` | OP | Fijar el nivel de evolución (útil para probar) |
| `/roles admin affinity <jugador> <elemento> <0-600>` | OP | Fijar la afinidad de un elemento del Chamán (útil para probar) |
| `/roles admin reset\|clearcooldown <jugador>` | OP | Borrar todos los roles / quitar el enfriamiento de cambio |

Las claves de habilidad y atributo van en inglés y en minúsculas (`mining`, `strength`…); el comando las autocompleta.

## Configuración (`config/aptitudes.json`)

Se genera en el primer arranque. Los campos que falten toman su valor por defecto y el archivo se reescribe para añadir los campos nuevos. Si el JSON está mal formado, se registra el error, se usan los valores por defecto y **el archivo no se sobrescribe**.

Grupos de campos: progresión (`maxSkillLevel`, `xpBase`, `xpExponent`, `pointsPerSkillLevel`, `startingPoints`, `maxPointsPerAttribute`, `allowSelfRespec`), comportamiento (`awardXpInCreative`, `awardXpForPlayerKills`, `showXpInActionBar`, `levelUpMessages`), fuentes de XP (`miningXp*`, `woodcuttingXpLog`, …), pasivas (`breakSpeedPerLevel`, `combatDamagePerLevel`, …) y valor por punto (`strengthAttackDamagePerPoint`, …).

## Arquitectura

```
src/main/java/dev/aptitudes/            (común: cliente + servidor)
├── Aptitudes.java                      ModInitializer: registra todo
├── config/AptitudesConfig.java         POJO + carga/guardado con Gson
├── data/
│   ├── Skill.java, PlayerAttribute.java   enums con su atributo vanilla y su escalado
│   ├── PlayerProgress.java             estado del jugador + Codec (persistencia)
│   ├── ProgressRules.java              reglas que se sincronizan al cliente
│   └── ModAttachments.java             Fabric Data Attachment API (NBT del jugador)
├── logic/
│   ├── ProgressManager.java            ÚNICA vía de mutación: XP, niveles, puntos, sincronización
│   ├── AttributeApplier.java           progreso → EntityAttributeModifier
│   ├── SkillEffects.java               velocidad de rotura (cálculo idéntico en ambos lados)
│   └── XpEvents.java                   eventos de Fabric API → XP
├── network/                            payloads S2C (sync) y C2S (allocate)
├── sync/ClientCache.java               copia de los datos en el cliente (sin clases de cliente)
├── role/
│   ├── Role.java, RoleNode.java, RoleTree.java   definición de roles y árboles
│   ├── Element.java                              elementos del Elementalista
│   ├── Evolution.java                            niveles de evolución, pruebas y títulos
│   ├── RoleData.java, RoleRules.java             estado persistente y reglas sincronizadas
│   ├── RoleManager.java                          ÚNICA vía de mutación de roles
│   └── RoleEvents.java                           XP de rol, torretas, tick
├── ability/
│   ├── AbilityManager.java             ranuras, energía, enfriamientos
│   ├── Abilities.java                  las 16 activas
│   ├── RolePassives.java               las 16 pasivas (atributos, tick, daño)
│   ├── Ultimates.java                  las 13 habilidades definitivas
│   ├── ElementEffects.java             proyectil, estallido y pasivas de los elementos
│   ├── ElementMix.java, ElementFusions.java   mezcla al vuelo y las 14 fusiones del Chamán (V103)
│   ├── Minions.java, MinionBrain.java  creación y comportamiento de los esbirros
│   ├── AbilityState.java, Targeting.java   invocaciones, soborno, contraataque y selección de objetivos
├── item/                               ModItems + bastón/pistola, saquito, llave
├── mixin/PlayerEntityMixin.java        velocidad de rotura
├── mixin/LivingEntityMixin.java        multiplicador de daño saliente y robo de vida
├── mixin/MobEntityMixin.java           filtro de objetivos (esbirros, torretas, soborno)
├── mixin/MerchantEntityMixin.java      evento de comercio (Mercader)
└── command/AptitudesCommand.java, RoleCommand.java
src/client/java/dev/aptitudes/client/   (solo cliente)
├── AptitudesClient.java                teclas K/J/V/B/N/M, receptores de red
├── ClientRoleState.java                copia local de roles, energía y enfriamientos
├── hud/AbilityHud.java                 barra de energía y ranuras
└── screen/AptitudesScreen.java, RolesScreen.java
```

### Decisiones de diseño

1. **Servidor autoritativo.** El cliente solo envía *peticiones* (asignar N puntos). El servidor valida el índice, la cantidad (como máximo 100 por paquete), los puntos disponibles y el máximo por atributo, y después reenvía el estado completo. La GUI nunca modifica el estado local.
2. **Puntos derivados, no almacenados.** `disponibles = iniciales + Σniveles·puntosPorNivel + bonus − asignados`. Así, los comandos de admin o los cambios de configuración no pueden desincronizar un contador. Si el resultado sale negativo (por ejemplo, al bajar `pointsPerSkillLevel`), se devuelven todos los puntos asignados y se avisa al jugador.
3. **Modificadores de atributos vanilla** con un `Identifier` fijo por fuente. La operación es idempotente (quitar y volver a añadir), y el combate, la vida o la velocidad se integran con el resto del juego y con otros mods sin código adicional. Son **persistentes** para que, al reconectar, la vida máxima ya esté aplicada cuando vanilla restaura la vida actual.
4. **Persistencia con Data Attachments** (`copyOnDeath`): sin archivos propios ni gestión de guardado manual. Se serializa con **claves de texto**, de modo que añadir o reordenar habilidades no rompe las partidas existentes.
5. **Sincronizar las reglas, no solo los datos.** La velocidad de minado la predice el cliente y la valida el servidor; si difieren, el bloque "reaparece". Por eso el servidor envía `breakSpeedPerLevel` y el cliente nunca usa su configuración local.
6. **Eventos antes que mixins.** Solo hay 4 mixins, cada uno en un punto que Fabric API 1.21.1 no cubre: velocidad de rotura, modificación de daño, elección de objetivo de los mobs y comercio completado. Los dos primeros multiplican el valor original y se componen bien con otros mods.
7. **Source sets separados** (`splitEnvironmentSourceSets`): es imposible referenciar por error clases de cliente desde el código que se ejecuta en un servidor dedicado.
8. **Los roles reutilizan los mismos patrones** que las habilidades: un gestor único (`RoleManager`), puntos derivados de los rangos (`1 + nivel/3 − rangos`), sincronización autoritativa y modificadores de atributos con id fijo por nodo.
9. **Habilidades de área solo contra hostiles** (monstruos o mobs que te tienen como objetivo), para no herir a aldeanos, mascotas ni jugadores por accidente.
10. **Invocaciones seguras** (torretas y esbirros): mueren sin soltar botín (`ALLOW_DEATH`), se registran *antes* de aparecer y, si quedaron guardadas en disco tras un reinicio, se retiran al cargarse.
11. **Esbirros sin reescribir la IA vanilla.** Solo se les elige el objetivo cada 10 ticks y se filtra `setTarget`, en lugar de sustituir sus metas de IA. Es más compatible y menos frágil.
12. **El Sello del gremio usa `UseEntityCallback`**, porque el aldeano abre su pantalla de comercio antes de que el ítem reciba `useOnEntity`.

### Limitaciones conocidas

Durante el Eclipse, las criaturas del evento buscan jugadores visibles a 48 bloques. Tras perderlos
de vista, van al último punto observado durante un máximo de seis segundos. Soborno y camuflaje
siguen funcionando.

El asalto del Eclipse de la candidata v47 solicita oleadas de 4/8 criaturas por jugador en Penumbra/Totalidad,
con garantías de élite y campeón condicionadas por espacio y presupuesto. Las unidades de élite llevan equipo
completo visible. Siete opciones permiten ajustar la presión; los multiplicadores previos se conservan.
Se limita la población por zona y por mundo, contando los Heraldos, y se respeta la proximidad real de los jugadores.
Detalles y guion de prueba: `docs/V47_ECLIPSE.md` y `docs/TESTING.md`. Pendiente de validación en partida.

| Limitación | Impacto | Posible mejora |
|---|---|---|
| El mod se necesita en cliente y servidor | Un cliente vanilla no dispone de las pantallas, recursos ni datos sincronizados; puede mostrar claves traducibles | Instalar la misma versión de Aptitudes y Fabric API para 1.21.1 en ambos lados |
| Mobs con IA de "Brain" (piglins, hoglins, warden) | Se corrigen cada 5 ticks (v19): entre dos revisiones pueden iniciar un ataque; el warden, muy agresivo, puede llegar a golpear | Mixin sobre sus tareas de ataque si hiciera falta |
| Rangos con evolución y potenciación | La evolución añade hasta +2; las activas combinadas se limitan a rango 6 y pueden ser potentes | Ajustar tras probar; la reducción combinada de enfriamientos está limitada al 60 % |
| Fuego del Averno y explosiones del Creeper modifican bloques | Cambios permanentes del mundo (según `uniqueGriefing`) | — |
| Quietud Eterna usa `NoAI` | Se repara al cargar, pero otro mod que lea `NoAI` podría verse afectado | — |
| Idiomas de la candidata (T8, fases 1–3) | Inglés y español; las seis variantes regionales copian el español de España. Portugués de Brasil, francés y alemán cubren las 3512 claves, incluidos interfaz, objetos, grimorio y nodos/sendas | Traducción inicial: revisión visual y con hablantes nativos pendiente antes de presentarla como revisada |
| La Amenaza se fija al aparecer la criatura | Moverla, cambiar parámetros o recargar no recalcula su anillo; las antiguas ya comprobadas no se escalan retroactivamente | Los parámetros nuevos se aplican a nuevas apariciones; desactivar Amenaza suspende sus efectos |
| El destilado mejorado depende de un Herbolista elegible | La ayuda termina al desconectarse, morir, cambiar de mundo, alejarse del límite o dejar de tener el rol activo | Mantener un Herbolista válido cerca o dentro del alcance tras abrir el soporte; ver `docs/CONFIGURATION.md` |

**Resueltas en la v16:** la Defensa solo da XP por daño realmente recibido (no por golpes bloqueados con
escudo ni ignorados por invulnerabilidad); un zombi esbirro que empieza a convertirse en ahogado se
disuelve antes de volverse hostil; el Bombardeo orbital ya no daña al lanzador, a jugadores, aldeanos ni
esbirros.

**Resueltas en la v17 (anti-granjas de colocar y romper):** romper un bloque colocado por un jugador no
da XP de habilidad ni activa los extras de los hitos (p. ej., Veta rica ya no duplica minerales colocados);
la XP de Ingeniero y de Druida por colocar solo cuenta colocaciones confirmadas, con rendimiento
decreciente. Las flores colocadas no cuentan para la prueba de Maestro (FIX-08), y la del Druida cuenta los árboles crecidos de brotes plantados por él, no la plantación. Sin mixins (`logic/PlacementTracker`). El registro (100 000
posiciones por mundo) se guarda con el mundo desde la v36; un bloque movido con pistón deja de estar marcado.

**Resueltas en la v18 (persistencia):** los tiempos de espera de habilidades, definitivas, firmas,
legendaria e Inmortalidad carmesí se guardan con el jugador (tiempo de juego del mundo principal): ya no
se reinician al reiniciar el servidor ni al salir y volver a entrar. Los bloques del Muro elemental se
guardan por mundo con su hora de caducidad: se retiran aunque el servidor se cierre con el muro levantado,
y romperlos no suelta objetos ni da XP. Limitación: una explosión que destruya el muro sí puede soltar
algún bloque (comportamiento vanilla de las explosiones).

**Resueltas en la v19:** la pantalla de roles (mínimo 322 px de alto) se desplaza con la rueda fuera del
árbol o con RePág/AvPág cuando no cabe (p. ej., escala de interfaz 4 en 1080p) y muestra una barra; el zoom
y la posición del árbol se conservan. Los mobs con IA de tipo Brain respetan el Soborno, el camuflaje del
Cambiaformas y el Heraldo de la Muerte (`BrainTargetFilter`, sin mixins).

**Resuelta en la v26:** las transformaciones cambian la caja de colisión y la altura de los ojos del
jugador según la forma (un murciélago cabe por huecos de 1 bloque; un mob enorme queda acotado a 1,2 de ancho y
2,6 de alto para no atascarse). Servidor y cliente calculan lo mismo (`morph/MorphSize`). Al volver a la forma
de jugador dentro de un hueco pequeño, el jugador puede asfixiarse como en vanilla: sal antes del hueco.

### Siguientes pasos sugeridos

- Recursos distintos por rol (Furia para el Bersérker, Maná para el Mago) en lugar de una energía común.
- Más nodos por rol (por ejemplo, una habilidad "definitiva" al nivel 25).
- Tests: `PlayerProgress`/`ProgressRules` son puros y testeables con JUnit; para la integración, Fabric GameTest.
- HUD opcional con una barra de XP de la última habilidad entrenada.

**v32 (retirada después, ver `CHANGELOG.md`):** cuatro runas engarzables en armas de rol, con dos ranuras persistentes y recetas en la Mesa del gremio. Ver `docs/BALANCE.md` y `docs/ROADMAP_APTITUDES.md`.

Tres jefes tienen fases propias en torres, santuarios y campamentos. Sus núcleos mejoran armas
de evolución desde la Mesa del gremio. En la fase final, el Centinela marca un círculo, el Oráculo
deja un centro seguro dentro de su anillo y el Campeón fija un cono hacia el jugador más cercano
al que puede alcanzar. Cada aviso da un segundo para esquivar o ponerse a cubierto.
Consulta el [balance de los jefes](docs/BALANCE.md#jefes-propios-v33-y-v56).

**v34:** el Eclipse. Cada 10 días el sol se oscurece en el Mundo Normal: cielo rojo, oleadas de élites y
campeones y el Heraldo del Eclipse a mediodía. Recompensas: Fragmentos, Núcleo y Runa del Eclipse. Comando
`/aptitudes eclipse`. Ver `docs/V34_ECLIPSE.md`, `docs/BALANCE.md` y `docs/CONFIGURATION.md`.

**v35 — Runas+ (retirada después):** runas de Escarcha, Trueno y Guardia; quitar la última runa en la Mesa del gremio
(Mayús + clic derecho, cuesta esmeraldas y la runa se pierde) y valores de las runas configurables.

**v36:** el registro anti-granjas de bloques colocados se guarda con cada mundo: reiniciar el servidor ya no
hace que los bloques colocados vuelvan a dar XP.

**v37 — Sonidos propios:** campana de aviso, inicio y totalidad del Eclipse, llegada del Heraldo, remate de
combo y engarzar/quitar runas. Sintetizados por programa (`tools/audio/gen_sounds.py`), con subtítulos.

**v38 — Versión publicable (1.3.7):** `CHANGELOG.md`, icono del mod, autor y enlaces en
`fabric.mod.json`, y la guía `docs/PUBLICACION.md` para Modrinth o CurseForge.

**v39 — Interfaz con escala grande:** la pantalla K se desplaza con la rueda si no cabe (720p/768p a escala 3,
1080p a escala 4) y la barra del Eclipse ya no tapa los avisos de la barra de acción.

**v40 — Pantalla de configuración:** `/aptitudes config`, la pestaña ⚙ de la pantalla K o Mod Menu. Los operadores
cambian la configuración del servidor en el juego (validada y guardada); los demás la ven en solo lectura. Los
tooltips de las runas muestran los valores reales del servidor.

**v41 — Eventos rotativos:** cada 10 días, un evento al azar sin repetir el anterior: el Eclipse, la **Niebla de
almas** (noche de criaturas de alma) o la **Lluvia de brasas** (meteoritos con minerales). `/aptitudes event`.

**v30 — Contratos del gremio:** fabrica un Tablón de contratos (papel y tablones). Cada día ofrece 3 contratos
(Caza, Entrega, Pesca, Encantamiento, Oficio, Forja, Evento o Jefe). Cóbralos para ganar esmeraldas, XP de rol
y reputación (Aprendiz → Oficial → Veterano → Maestro). Ver el capítulo «Contratos del gremio» del grimorio.

**v46.1 — Piedras angulares:** al nivel 50 cada senda termina en una piedra angular con efecto propio:
Carnicería (curas y Prisa al matar), Baluarte (absorción y resistencia con poca vida), Sobrecarga (cada 4.ª
habilidad gratis), Detonación (explosión al matar), Contagio (los efectos pasan a enemigos cercanos), Legión (+1
esbirro), Espectro (crítico seguro tras esquivar), Fortuna (más botín), Tempestad (chispas) o Santuario (cura al
grupo). Un icono encima de la barra de habilidades muestra si está lista.

**v46 — Nivel 50 y Sendas exclusivas:** el nivel máximo de rol sube a 50. Cada rol sigue **una** senda de las
tres; cada senda crece hasta el nivel 40 con una **bifurcación** en el 32 (eliges una de dos ramas) y un último
escalón ×1,5. Ábrelas con el botón «Sendas» de la pantalla de roles (J). Si tenías dos sendas, conservas la de
más rangos y recuperas los puntos de la otra.

**v31 — Logros:** pestaña «Aptitudes» en la pantalla de avances (tecla L) con 17 logros: descansar en una Hoguera,
nivel de alma 10, elegir rol, evolucionar a Maestro y a Definitivo, remate de combo, nivel 50 en una habilidad,
engarzar una runa, derrotar a un jefe y al Heraldo del Eclipse, sobrevivir a cada evento del mundo, formar un grupo,
cobrar 1 y 10 contratos y llegar a Maestro del gremio. Lo que ya habías conseguido antes se reconoce al entrar.
