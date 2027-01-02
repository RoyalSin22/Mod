"""Traducción inicial de interfaz y objetos (T8, fase 1). Orden: pt_br, fr_fr, de_de.

Los textos del grimorio y los nodos se incorporan en sus fases; las filas generadas
de interfaz se mantienen en UI de gen_evolved_lang y gen_path_lang.
"""

LOCALES = ('pt_br', 'fr_fr', 'de_de')
TRANSLATIONS = {}
# MEM-1: nombres y descripciones de las piedras angulares. No van a los JSON (el juego usa el nodo S7);
# gen_path_lang.py los toma para escribir la descripción de ese nodo en pt/fr/de.
KEYSTONE_TEXT = {}


def add(prefix, rows, target=TRANSLATIONS):
    for row in rows.strip().splitlines():
        if not row.strip():
            continue
        key, *values = row.split('¦')
        key = prefix + key
        if len(values) != 3 or key in target:
            raise ValueError(f'Fila inválida o duplicada: {key}')
        target[key] = tuple(v.replace('\\n', '\n') for v in values)


add('', """
key.aptitudes.open¦Abrir habilidades e atributos¦Ouvrir les compétences et attributs¦Fertigkeiten und Attribute öffnen
category.aptitudes¦Aptitudes¦Aptitudes¦Aptitudes
screen.aptitudes.title¦Habilidades e atributos¦Compétences et attributs¦Fertigkeiten und Attribute
screen.aptitudes.skills¦Habilidades¦Compétences¦Fertigkeiten
screen.aptitudes.attributes¦Atributos¦Attributs¦Attribute
screen.aptitudes.points¦Pontos disponíveis: %s¦Points disponibles : %s¦Verfügbare Punkte: %s
screen.aptitudes.level¦Nv. %s¦Niv. %s¦Stufe %s
screen.aptitudes.max¦MÁX¦MAX¦MAX
screen.aptitudes.xp¦XP: %s / %s¦XP : %s / %s¦EP: %s / %s
screen.aptitudes.waiting¦Aguardando dados do servidor...¦En attente des données du serveur...¦Warte auf Serverdaten...
itemGroup.aptitudes.items¦Aptitudes¦Aptitudes¦Aptitudes
""")

add('skill.aptitudes.', """
mining¦Mineração¦Minage¦Bergbau
mining.desc¦Evolui ao minerar pedras e minérios. Passivas: mineração mais rápida e ARMADURA.¦Progresse en minant la roche et les minerais. Passifs : minage plus rapide et ARMURE.¦Steigt durch den Abbau von Stein und Erzen. Passive Boni: schnellerer Abbau und RÜSTUNG.
excavation¦Escavação¦Excavation¦Graben
excavation.desc¦Evolui ao escavar. Passivas: escavação mais rápida e RESISTÊNCIA A RECUO.¦Progresse en creusant. Passifs : excavation plus rapide et RÉSISTANCE AU RECUL.¦Steigt durch Graben. Passive Boni: schnelleres Graben und RÜCKSTOSSRESISTENZ.
woodcutting¦Corte de madeira¦Bûcheronnage¦Holzfällen
woodcutting.desc¦Evolui ao cortar troncos. Passivas: corte mais rápido e VIDA MÁXIMA.¦Progresse en coupant des bûches. Passifs : coupe plus rapide et SANTÉ MAXIMALE.¦Steigt durch das Fällen von Stämmen. Passive Boni: schnelleres Fällen und MAXIMALES LEBEN.
farming¦Agricultura¦Agriculture¦Landwirtschaft
farming.desc¦Evolui ao colher plantações. Passivas: colheita dupla e SORTE.¦Progresse en récoltant les cultures. Passifs : récolte double et CHANCE.¦Steigt durch das Ernten von Pflanzen. Passive Boni: doppelte Ernte und GLÜCK.
combat¦Combate¦Combat¦Nahkampf
combat.desc¦Evolui com abates corpo a corpo. Passiva: mais dano corpo a corpo (%).¦Progresse avec les éliminations au corps à corps. Passif : dégâts de mêlée accrus (%).¦Steigt durch Nahkampftötungen. Passiver Bonus: mehr Nahkampfschaden (%).
archery¦Arco e flecha¦Tir à l'arc¦Bogenschießen
archery.desc¦Evolui com abates por projéteis. Passiva: mais dano de flechas.¦Progresse avec les éliminations par projectile. Passif : dégâts des flèches accrus.¦Steigt durch Tötungen mit Projektilen. Passiver Bonus: mehr Pfeilschaden.
defense¦Defesa¦Défense¦Verteidigung
defense.desc¦Evolui ao receber golpes. Passivas: ARMADURA, ROBUSTEZ e resistência a explosões.¦Progresse en subissant des coups. Passifs : ARMURE, ROBUSTESSE et résistance aux explosions.¦Steigt durch erlittene Treffer. Passive Boni: RÜSTUNG, RÜSTUNGSHÄRTE und Explosionsresistenz.
agility¦Agilidade¦Agilité¦Beweglichkeit
agility.desc¦Evolui ao correr. Passivas: VELOCIDADE e queda segura.¦Progresse en sprintant. Passifs : VITESSE et chute amortie.¦Steigt durch Sprinten. Passive Boni: GESCHWINDIGKEIT und sichere Fallhöhe.
fishing¦Pesca¦Pêche¦Angeln
fishing.desc¦Evolui ao pescar. Passivas: SORTE e pesca dupla.¦Progresse en pêchant. Passifs : CHANCE et prise double.¦Steigt durch das Fangen von Fischen. Passive Boni: GLÜCK und doppelter Fang.
enchanting¦Encantamento¦Enchantement¦Verzaubern
enchanting.desc¦Evolui ao encantar na mesa de encantamentos. Passivas: restituição de níveis e MANA máximo.¦Progresse en enchantant à la table d'enchantement. Passifs : remboursement de niveaux et MANA maximal.¦Steigt durch Verzaubern am Zaubertisch. Passive Boni: Stufenerstattung und maximales MANA.
""")

add('attribute.aptitudes.', """
strength¦Força¦Force¦Stärke
strength.desc¦Aumenta o dano corpo a corpo.¦Augmente les dégâts de mêlée.¦Erhöht den Nahkampfschaden.
dexterity¦Destreza¦Dextérité¦Geschicklichkeit
dexterity.desc¦Aumenta a velocidade de ataque.¦Augmente la vitesse d'attaque.¦Erhöht die Angriffsgeschwindigkeit.
endurance¦Resistência¦Endurance¦Ausdauer
endurance.desc¦Aumenta a armadura.¦Augmente l'armure.¦Erhöht die Rüstung.
luck¦Sorte¦Chance¦Glück
luck.desc¦Melhora o saque (baús e pesca).¦Améliore le butin (coffres et pêche).¦Verbessert die Beute (Truhen und Angeln).
""")

add('aptitudes.', """
levelup¦%s alcançou o nível %s! (+%s pontos de atributo)¦%s atteint le niveau %s ! (+%s points d'attribut)¦%s hat Stufe %s erreicht! (+%s Attributpunkte)
xp_gain¦+%s XP de %s (%s/%s)¦+%s XP de %s (%s/%s)¦+%s EP für %s (%s/%s)
allocations_reset¦Seus pontos de atributo foram restituídos porque os pontos disponíveis mudaram.¦Vos points d'attribut ont été remboursés, car vos points disponibles ont changé.¦Deine Attributpunkte wurden erstattet, weil sich deine verfügbaren Punkte geändert haben.
""")

add('aptitudes.cmd.', """
header¦— Aptitudes de %s —¦— Aptitudes de %s —¦— Aptitudes von %s —
skill_line¦%s: nível %s (%s/%s XP)¦%s : niveau %s (%s/%s XP)¦%s: Stufe %s (%s/%s EP)
attribute_line¦%s: %s/%s¦%s : %s/%s¦%s: %s/%s
points¦Pontos não gastos: %s¦Points inutilisés : %s¦Unverteilte Punkte: %s
allocated¦%s ponto(s) atribuído(s) a %s.¦%s point(s) attribué(s) à %s.¦%s Punkt(e) für %s verteilt.
allocate_fail¦Não foi possível atribuir pontos (sem pontos disponíveis ou atributo no máximo).¦Impossible d'attribuer des points (aucun point disponible ou attribut au maximum).¦Punkte konnten nicht verteilt werden (keine Punkte verfügbar oder Attribut am Maximum).
respec_done¦Pontos de atributo restituídos.¦Points d'attribut remboursés.¦Attributpunkte erstattet.
respec_disabled¦A redistribuição está desativada neste servidor.¦La réattribution est désactivée sur ce serveur.¦Die Neuverteilung ist auf diesem Server deaktiviert.
unknown_skill¦Habilidade desconhecida: %s¦Compétence inconnue : %s¦Unbekannte Fertigkeit: %s
unknown_attribute¦Atributo desconhecido: %s¦Attribut inconnu : %s¦Unbekanntes Attribut: %s
setlevel¦O nível de %s de %s foi definido como %s.¦Le niveau de %s de %s est défini à %s.¦%s von %s auf Stufe %s gesetzt.
addxp¦%s XP de %s concedidos a %s.¦%s XP de %s accordés à %s.¦%s EP für %s an %s vergeben.
addpoints¦%s pontos extras concedidos a %s.¦%s points bonus accordés à %s.¦%s Bonuspunkte an %s vergeben.
reset¦O progresso de %s foi reiniciado.¦La progression de %s a été réinitialisée.¦Der Fortschritt von %s wurde zurückgesetzt.
reload¦Configuração do Aptitudes recarregada.¦Configuration d'Aptitudes rechargée.¦Aptitudes-Konfiguration neu geladen.
""")

add('aptitudes.', """
cmd.locate_found¦%s mais próximo: %s (a %s blocos)¦%s le plus proche : %s (à %s blocs)¦Nächste Struktur (%s): %s (%s Blöcke entfernt)
cmd.locate_none¦Ainda não há %s registrado neste mundo. Só são indexadas as estruturas geradas com esta versão: explore terreno novo ou use /aptitudes place %s.¦Aucun(e) %s enregistré(e) dans ce monde pour l'instant. Seules les structures générées avec cette version sont indexées : explorez un nouveau terrain ou utilisez /aptitudes place %s.¦Noch keine Struktur „%s“ in dieser Welt erfasst. Nur mit dieser Version erzeugte Strukturen werden erfasst: Erkunde neues Gelände oder nutze /aptitudes place %s.
cmd.locate_searching¦Procurando %s em terreno inexplorado (pode levar alguns segundos)…¦Recherche de %s en terrain inexploré (cela peut prendre quelques secondes)…¦Suche nach %s in unerkundetem Gelände (das kann einige Sekunden dauern)…
cmd.locate_progress¦Ainda procurando… explorado até %s blocos de distância.¦Recherche en cours… exploré jusqu'à %s blocs de distance.¦Suche läuft… bis %s Blöcke Entfernung erkundet.
cmd.locate_partial¦Procurou-se até %s blocos sem encontrar %s. Execute o comando de novo para continuar procurando.¦Recherche jusqu'à %s blocs sans trouver %s. Relancez la commande pour continuer.¦Bis %s Blöcke Entfernung gesucht, ohne %s zu finden. Führe den Befehl erneut aus, um weiterzusuchen.
cmd.unknown_structure¦Estrutura desconhecida: %s¦Structure inconnue : %s¦Unbekannte Struktur: %s
cmd.place_ok¦%s gerado em %s.¦%s généré en %s.¦%s erzeugt bei %s.
cmd.place_fail¦Nenhum local plano e seco encontrado em %s blocos. Vá para um terreno plano (sem água nem montanhas) e tente de novo.¦Aucun site plat et sec trouvé dans un rayon de %s blocs. Allez sur un terrain plat (ni eau ni montagnes) et réessayez.¦Kein flacher, trockener Platz im Umkreis von %s Blöcken gefunden. Geh auf flaches Gelände (kein Wasser, keine Berge) und versuche es erneut.
cmd.worldgen_header¦Relatório de geração: raio %s ao redor de x=%s, z=%s¦Rapport de génération : rayon %s autour de x=%s, z=%s¦Generierungsbericht: Radius %s um x=%s, z=%s
cmd.worldgen_line¦%s: %s · vizinho mais próximo em média a %s blocos · colocação p50 %s ms, p95 %s ms (medidas: %s)¦%s : %s · plus proche voisin à %s blocs en moyenne · placement p50 %s ms, p95 %s ms (mesures : %s)¦%s: %s · nächster Nachbar im Mittel %s Blöcke · Platzierung p50 %s ms, p95 %s ms (gemessen: %s)
cmd.worldgen_none¦%s: nenhuma¦%s : aucune¦%s: keine
cmd.worldgen_note¦Só conta o que já foi gerado. Nas estruturas grandes, o tempo é a soma das partes geradas até agora.¦Seul ce qui est déjà généré est compté. Pour les grandes structures, le temps est la somme des parties générées jusqu'ici.¦Nur bereits Erzeugtes wird gezählt. Bei großen Strukturen ist die Zeit die Summe der bisher erzeugten Teile.
structure.custodian_temple¦Templo do Custódio¦Temple du Gardien¦Tempel des Wächters
structure.tower¦torre em ruínas¦tour en ruine¦Turmruine
structure.bonfire_shrine¦santuário da Fogueira¦sanctuaire du Feu de camp¦Lagerfeuer-Schrein
structure.camp¦acampamento¦campement¦Lager
""")

add('key.aptitudes.', """
roles¦Abrir classes¦Ouvrir les rôles¦Rollen öffnen
ability_1¦Habilidade 1 (classe principal)¦Capacité 1 (rôle principal)¦Fähigkeit 1 (Hauptrolle)
ability_2¦Habilidade 2 (classe principal)¦Capacité 2 (rôle principal)¦Fähigkeit 2 (Hauptrolle)
ability_3¦Habilidade 3 (classe secundária)¦Capacité 3 (rôle secondaire)¦Fähigkeit 3 (Nebenrolle)
ability_4¦Habilidade 4 (classe secundária)¦Capacité 4 (rôle secondaire)¦Fähigkeit 4 (Nebenrolle)
""")

add('screen.aptitudes.', """
roles.title¦Classes¦Rôles¦Rollen
roles.set_primary¦Definir principal¦Choisir comme principal¦Als Hauptrolle
roles.set_secondary¦Definir secundária¦Choisir comme secondaire¦Als Nebenrolle
roles.active¦Ativa¦Actif¦Aktiv
roles.passive¦Passiva¦Passif¦Passiv
roles.requires¦Próximo grau: nível %s¦Rang suivant : niveau %s¦Nächster Rang: Stufe %s
elements.header¦Elementos: %s/%s (máx. %s)¦Éléments : %s/%s (max %s)¦Elemente: %s/%s (max. %s)
elements.choose¦Escolha um elemento!¦Choisissez un élément !¦Wähle ein Element!
elements.next¦Próximo no nível %s¦Suivant au niveau %s¦Nächstes auf Stufe %s
evolve¦Evoluir¦Évoluer¦Entwickeln
evolve.maxed¦Esta classe alcançou sua forma definitiva.¦Ce rôle a atteint sa forme ultime.¦Diese Rolle hat ihre ultimative Form erreicht.
evolve.to¦Evoluir para: %s¦Évoluer en : %s¦Entwickeln zu: %s
evolve.active¦Classe principal ou secundária¦Rôle principal ou secondaire¦Haupt- oder Nebenrolle
evolve.boss¦Derrote o Wither, o Dragão ou o Defensor com esta classe ativa¦Vaincre le Wither, le Dragon ou le Warden avec ce rôle actif¦Besiege Wither, Drache oder Warden mit dieser aktiven Rolle
evolve.item¦Consome: %s¦Consomme : %s¦Verbraucht: %s
synergy.specialization¦Especialização: +15% XP de classe¦Spécialisation : +15% d'XP de rôle¦Spezialisierung: +15% Rollen-EP
synergy.versatility¦Versatilidade: +15 de mana máximo¦Polyvalence : +15 de mana maximal¦Vielseitigkeit: +15 maximales Mana
forms.header¦Formas (clique para escolher)¦Formes (cliquer pour choisir)¦Formen (zum Wählen anklicken)
forms.selected¦Selecionada¦Sélectionnée¦Ausgewählt
forms.unlocked¦Desbloqueada¦Débloquée¦Freigeschaltet
forms.kills¦Derrotados: %s/%s¦Vaincus : %s/%s¦Besiegt: %s/%s
confirm¦Confirmar¦Confirmer¦Bestätigen
reset¦Redefinir¦Réinitialiser¦Zurücksetzen
tab.attributes¦Atributos¦Attributs¦Attribute
tab.skills¦Habilidades¦Compétences¦Fertigkeiten
tab.roles¦Classes¦Rôles¦Rollen
hint.attributes¦↑↓ Selecionar  ←→ Ajustar  Shift ×5  Enter Confirmar  Tab Página¦↑↓ Sélection  ←→ Ajuster  Maj ×5  Entrée Confirmer  Tab Page¦↑↓ Auswahl  ←→ Anpassen  Umschalt ×5  Eingabe Bestätigen  Tab Seite
hint.tabs¦Tab: próxima página · Shift+Tab: anterior¦Tab : page suivante · Maj+Tab : précédente¦Tab: nächste Seite · Umschalt+Tab: vorherige
attribute_points¦Pontos de atributo¦Points d'attribut¦Attributpunkte
base_stats¦Estatísticas básicas¦Statistiques de base¦Grundwerte
details¦Detalhes¦Détails¦Details
points_invested¦%s pontos investidos¦%s points investis¦%s investierte Punkte
per_point¦Por ponto¦Par point¦Pro Punkt
limit¦Limite¦Limite¦Grenze
roles.upgrade¦Melhorar¦Améliorer¦Verbessern
roles.tree¦Árvore¦Arbre¦Baum
roles.elements¦Elementos¦Éléments¦Elemente
roles.forms¦Formas¦Formes¦Formen
node.core¦Núcleo da classe¦Cœur du rôle¦Rollenkern
node.signature¦Característica (Z)¦Signature (Z)¦Signatur (Z)
node.ultimate¦Definitiva (R)¦Ultime (R)¦Ultimative (R)
node.signature_req¦Desbloqueada no estágio Mestre · 60 de mana · 120 s¦Débloquée au stade Maître · 60 de mana · 120 s¦Ab Stufe Meister · 60 Mana · 120 s
node.ultimate_req¦Desbloqueada no estágio Definitivo · 80 de mana · 180 s¦Débloquée au stade Ultime · 80 de mana · 180 s¦Ab Stufe Ultimativ · 80 Mana · 180 s
node.rank¦Grau %s/%s (+%s de evolução)¦Rang %s/%s (+%s d'évolution)¦Rang %s/%s (+%s Entwicklung)
node.cost¦%s de mana, %s s¦%s de mana, %s s¦%s Mana, %s s
elements.active¦Ativo¦Actif¦Aktiv
elements.mastered¦Dominado¦Maîtrisé¦Gemeistert
elements.available¦Clique para escolher¦Cliquer pour choisir¦Zum Wählen anklicken
elements.swap¦Clique para trocar¦Cliquer pour échanger¦Zum Tauschen anklicken
elements.locked¦Sem espaço livre¦Aucun emplacement libre¦Kein freier Platz
elements.swaps¦Trocas de elemento: %s (uma a cada 5 níveis)¦Échanges d'élément : %s (un tous les 5 niveaux)¦Elementwechsel: %s (einer alle 5 Stufen)
elements.swap_title¦Trocar elemento?¦Échanger l'élément ?¦Element tauschen?
elements.swap_confirm¦%s será trocado por %s. Gasta 1 das suas %s trocas.¦%s sera remplacé par %s. Cela utilise 1 de vos %s échanges.¦%s wird durch %s ersetzt. Das verbraucht 1 deiner %s Wechsel.
elements.level¦%s · %s¦%s · %s¦%s · %s
elements.affinity¦Afinidade: %s/%s (cresce com o uso)¦Affinité : %s/%s (augmente à l'usage)¦Affinität: %s/%s (steigt durch Nutzung)
elements.affinity_max¦Afinidade no máximo¦Affinité au maximum¦Affinität auf dem Höchstwert
elements.combat¦%s, enquanto ativo: %s¦%s, s'il est actif : %s¦%s, solange aktiv: %s
elements.utility¦%s, sempre: %s¦%s, toujours : %s¦%s, immer: %s
elements.unlock¦Nível %s da classe¦Niveau %s du rôle¦Rollenstufe %s
soul_level¦Nível de alma¦Niveau d'âme¦Seelenstufe
xp_cost¦Custo (níveis de XP)¦Coût (niveaux d'XP)¦Kosten (EP-Stufen)
need_bonfire¦Suba de nível em uma Fogueira¦Montez de niveau à un feu de camp¦Steige an einem Leuchtfeuer auf
level_up¦Subir de nível¦Monter de niveau¦Stufe erhöhen
node.stat¦Treinamento¦Entraînement¦Training
node.upgrade¦Melhorar¦Améliorer¦Verbessern
skills_passives¦Habilidades e suas passivas (evoluem com o uso)¦Compétences et passifs (progression par l'usage)¦Fertigkeiten und passive Boni (steigen durch Nutzung)
passives¦Passivas:¦Passifs :¦Passive Boni:
affinity¦★ Afinidade de classe: +%s%%¦★ Affinité de rôle : +%s%%¦★ Rollenaffinität: +%s%%
node.path¦Caminho¦Voie¦Pfad
milestones¦Marcos:¦Paliers :¦Meilensteine:
milestone_line¦Nv. %s · %s: %s¦Niv. %s · %s : %s¦St. %s · %s: %s
equip¦Espaço %s¦Emplacement %s¦Platz %s
node.mechanic¦Mecânica da classe¦Mécanique du rôle¦Rollenmechanik
node.reactive¦Passiva reativa¦Passif réactif¦Reaktive passive Fähigkeit
node.needs¦Requer: %s¦Nécessite : %s¦Benötigt: %s
node.legend_taken¦Obtida por %s (lendárias exclusivas)¦Détenue par %s (légendaires exclusives)¦Vergeben an %s (exklusive legendäre Fähigkeiten)
roles.rebirths¦Trocas de classe: %s¦Changements de rôle : %s¦Rollenwechsel: %s
roles.need_ritual¦Trocar classe: ritual na Fogueira¦Changer de rôle : rituel au feu de camp¦Rolle wechseln: Leuchtfeuerritual
tree.hint¦Arrastar ou roda: mover · Ctrl+roda: zoom · C: centralizar¦Glisser ou molette : déplacer · Ctrl+molette : zoom · C : centrer¦Ziehen oder Mausrad: verschieben · Strg+Mausrad: Zoom · C: zentrieren
tree.hint_scroll¦Roda: mover · Ctrl+roda: zoom · PgUp/PgDn: janela¦Molette : déplacer · Ctrl+molette : zoom · Page préc./suiv. : fenêtre¦Mausrad: verschieben · Strg+Mausrad: Zoom · Bild auf/ab: Fenster
tree.section_veteran¦Veterano¦Vétéran¦Veteran
tree.section_ascent¦Ascensão¦Ascension¦Aufstieg
tree.section_veteran_note¦Níveis 34–38¦Niveaux 34–38¦Stufen 34–38
tree.section_ascent_note¦Exige Mestre · níveis 42–48¦Exige Maître · niveaux 42–48¦Erfordert Meister · Stufen 42–48
tree.section_mastery¦Maestria¦Maîtrise¦Meisterschaft
hud_config¦Ajustes do HUD¦Réglages de l'ATH¦HUD-Einstellungen
hud.scale¦Escala: %s%%¦Échelle : %s%%¦Skalierung: %s%%
hud.souls_bars¦Barras de estado¦Barres d'état¦Statusleisten
hud.mechanic¦Mecânica da classe¦Mécanique du rôle¦Rollenmechanik
hud.damage_numbers¦Números de dano¦Nombres de dégâts¦Schadenszahlen
hud.screen_effects¦Efeitos de tela¦Effets d'écran¦Bildschirmeffekte
hud.cast_animations¦Animações 3D¦Animations 3D¦3D-Animationen
hud.visible¦HUD visível¦ATH visible¦HUD sichtbar
hud.reset¦Redefinir¦Réinitialiser¦Zurücksetzen
hud.drag¦Arraste a barra de habilidades para movê-la¦Glissez la barre de capacités pour la déplacer¦Ziehe die Fähigkeitsleiste, um sie zu verschieben
tree.passives¦PASSIVAS¦PASSIFS¦PASSIVE
tree.actives¦ATIVAS¦ACTIFS¦AKTIVE
node.legendary¦Lendária¦Légendaire¦Legendär
accessories¦Acessórios¦Accessoires¦Accessoires
accessories.ring¦Anéis¦Anneaux¦Ringe
accessories.amulet¦Amuleto¦Amulette¦Amulett
guide¦Grimório de Aptitudes¦Grimoire d'Aptitudes¦Aptitudes-Grimoire
guide.scroll¦Roda: %s / %s¦Molette : %s / %s¦Mausrad: %s / %s
guide.chapter¦Capítulo %s de %s¦Chapitre %s sur %s¦Kapitel %s von %s
guide.click_recipe¦Clique: receita e detalhes¦Clic : recette et détails¦Klick: Rezept und Details
guide.click_details¦Clique: detalhes¦Clic : détails¦Klick: Details
guide.recipes_count¦%s receitas¦%s recettes¦%s Rezepte
guide.search¦Buscar…¦Rechercher…¦Suchen…
guide.no_recipes_synced¦As receitas ainda não estão disponíveis. Entre em um mundo (ou servidor) com o mod para vê-las.¦Les recettes ne sont pas encore disponibles. Rejoignez un monde (ou serveur) avec le mod pour les voir.¦Rezepte sind noch nicht verfügbar. Betritt eine Welt (oder einen Server) mit dem Mod, um sie zu sehen.
guide.back¦‹ Voltar¦‹ Retour¦‹ Zurück
guide.no_recipe¦Não tem receita de fabricação: é obtido como saque, de elites e campeões, do aldeão da guilda ou ao evoluir sua classe (veja o capítulo correspondente).¦Cet objet n'a pas de recette : il s'obtient en butin, sur les élites et champions, auprès du villageois de guilde ou en faisant évoluer votre rôle (voir le chapitre associé).¦Kein Herstellungsrezept: Erhältlich als Beute, von Elitegegnern und Champions, beim Gildendorfbewohner oder durch Rollenentwicklung (siehe zugehöriges Kapitel).
guide.shapeless¦Fabricação (qualquer disposição)¦Fabrication (disposition libre)¦Herstellung (beliebige Anordnung)
guide.shaped¦Fabricação (formato exato)¦Fabrication (forme exacte)¦Herstellung (genaue Anordnung)
guide.crafting_table¦Bancada de trabalho¦Établi¦Werkbank
guide.guild_desk¦Mesa da guilda (vila da guilda)¦Table de guilde (village de guilde)¦Gildentisch (Gildendorf)
guide.used_in¦Usado em:¦Utilisé dans :¦Verwendet für:
elements.fusion¦%s (com %s)¦%s (avec %s)¦%s (mit %s)
node.weapon¦Arma de evolução¦Arme d'évolution¦Entwicklungswaffe
node.weapon_blade¦Lâmina de classe: com a classe ativa, cria um corte de sua cor, carrega seu recurso e (Definitivo) cura um pouco ao acertar.¦Lame de rôle : avec le rôle actif, produit un balayage de sa couleur, charge sa ressource et (Ultime) soigne légèrement à l'impact.¦Rollenklinge: Mit aktiver Rolle erzeugt sie einen farbigen Schwung, lädt die Ressource und heilt (Ultimativ) bei Treffern leicht.
node.weapon_focus¦Foco de classe: disparo instantâneo da cor da classe que custa mana; o dano aumenta com o nível da classe.¦Focaliseur de rôle : tir instantané de la couleur du rôle coûtant du mana ; dégâts accrus avec le niveau du rôle.¦Rollenfokus: Sofortschuss in der Rollenfarbe, der Mana kostet; mehr Schaden mit der Rollenstufe.
node.weapon_master_req¦Obtida ao evoluir para Mestre¦Obtenue en évoluant au stade Maître¦Erhalten bei der Entwicklung zum Meister
weapon.claim¦Resgatar¦Réclamer¦Abholen
hud.eclipse_sky¦Céu do Eclipse¦Ciel de l'Éclipse¦Finsternishimmel
tab.config¦⚙¦⚙¦⚙
config¦Ajustes do Aptitudes¦Réglages d'Aptitudes¦Aptitudes-Einstellungen
config.search¦Buscar opção…¦Rechercher une option…¦Option suchen…
config.client¦HUD e efeitos…¦ATH et effets…¦HUD und Effekte…
config.local¦Valores locais¦Valeurs locales¦Lokale Werte
config.editable¦Servidor · você pode editar¦Serveur · modification autorisée¦Server · bearbeitbar
config.readonly¦Servidor · somente leitura¦Serveur · lecture seule¦Server · schreibgeschützt
config.none¦Nenhuma opção encontrada.¦Aucune option correspondante.¦Keine passende Option.
config.hint¦✔ ou Enter aplica o valor. Passe o mouse sobre uma opção para ver o que ela faz.¦✔ ou Entrée applique la valeur. Survolez une option pour voir ce qu’elle fait.¦✔ oder Enter übernimmt den Wert. Fahre über eine Option, um zu sehen, was sie bewirkt.
config.default¦Padrão: %s¦Par défaut : %s¦Standard: %s
config.category¦Categoria: %s¦Catégorie : %s¦Kategorie: %s
config.category.all¦Todas¦Toutes¦Alle
config.category.progression¦Progressão¦Progression¦Fortschritt
config.category.combat¦Combate¦Combat¦Kampf
config.category.roles¦Classes¦Rôles¦Klassen
config.category.events¦Eventos¦Événements¦Ereignisse
config.category.world¦Mundo¦Monde¦Welt
config.category.bosses¦Chefes¦Boss¦Bosse
config.category.interface¦Interface¦Interface¦Oberfläche
config.category.performance¦Desempenho¦Performances¦Leistung
config.profile.button¦Perfil…¦Profil…¦Profil…
config.profile.title¦Perfis de dificuldade¦Profils de difficulté¦Schwierigkeitsprofile
config.profile.hint¦Só estas opções mudam; o resto fica igual.¦Seules ces options changent ; le reste ne bouge pas.¦Nur diese Optionen ändern sich; der Rest bleibt gleich.
config.profile.current¦Atual¦Actuel¦Aktuell
config.profile.casual¦Casual¦Détente¦Entspannt
config.profile.normal¦Normal¦Normal¦Normal
config.profile.souls¦Souls¦Souls¦Souls
config.profile.confirm_title¦Aplicar o perfil %s?¦Appliquer le profil %s ?¦Profil %s anwenden?
config.profile.confirm¦Altera a configuração do servidor para todos os jogadores. Depois você ainda pode editar cada opção.¦Modifie la configuration du serveur pour tous les joueurs. Vous pourrez encore modifier chaque option ensuite.¦Ändert die Serverkonfiguration für alle Spieler. Danach kannst du jede Option weiterhin anpassen.
hud.tutorial¦Tutorial¦Tutoriel¦Tutorial
""")

add('aptitudes.cmd.', """
unknown_role¦Classe desconhecida: %s¦Rôle inconnu : %s¦Unbekannte Rolle: %s
roles_header¦— Classes de %s —¦— Rôles de %s —¦— Rollen von %s —
role_line¦%s: nível %s (%s/%s XP), %s ponto(s) livre(s) %s¦%s : niveau %s (%s/%s XP), %s point(s) libre(s) %s¦%s: Stufe %s (%s/%s EP), %s freie(r) Punkt(e) %s
primary_set¦%s agora é sua classe principal.¦%s est désormais votre rôle principal.¦%s ist jetzt deine Hauptrolle.
secondary_set¦%s agora é sua classe secundária.¦%s est désormais votre rôle secondaire.¦%s ist jetzt deine Nebenrolle.
role_same¦Essa classe já ocupa esse espaço.¦Ce rôle occupe déjà cet emplacement.¦Diese Rolle belegt diesen Platz bereits.
learned¦%s melhorado para o grau %s.¦%s amélioré au rang %s.¦%s auf Rang %s verbessert.
cooldown_cleared¦Recarga de troca de classe removida para %s.¦Délai de changement de rôle effacé pour %s.¦Rollenwechsel-Abklingzeit für %s aufgehoben.
settier¦%s de %s definido como %s.¦%s de %s défini à %s.¦%s von %s auf %s gesetzt.
affinity¦Afinidade de %s de %s definida como %s.¦Affinité %s de %s définie à %s.¦%s-Affinität von %s auf %s gesetzt.
unknown_unique¦Habilidade única desconhecida: %s¦Capacité unique inconnue : %s¦Unbekannte einzigartige Fähigkeit: %s
unique_header¦— Habilidades únicas —¦— Capacités uniques —¦— Einzigartige Fähigkeiten —
unique_line¦%s: %s¦%s : %s¦%s: %s
unique_revoked¦%s está disponível novamente.¦%s est de nouveau disponible.¦%s ist wieder verfügbar.
""")

add('key.aptitudes.', """
cycle_element¦Trocar elemento (Xamã); segure para a roda¦Changer d'élément (Chaman) ; maintenir pour la roue¦Element wechseln (Schamane); halten für das Rad
ability_5¦Habilidade definitiva¦Capacité ultime¦Ultimative Fähigkeit
ability_6¦Habilidade única¦Capacité unique¦Einzigartige Fähigkeit
ability_7¦Habilidade característica¦Capacité signature¦Signaturfähigkeit
toggle_hud¦Alternar HUD (Shift: ajustes)¦Afficher/masquer l'ATH (Maj : réglages)¦HUD umschalten (Umschalt: Einstellungen)
accessories¦Acessórios¦Accessoires¦Accessoires
party¦Abrir menu do grupo¦Ouvrir le menu de groupe¦Gruppenmenü öffnen
""")

add('attribute.aptitudes.', """
vigor¦Vigor¦Vigueur¦Vitalität
vigor.desc¦Aumenta a vida máxima.¦Augmente la santé maximale.¦Erhöht das maximale Leben.
mind¦Mente¦Esprit¦Geist
mind.desc¦Aumenta o mana máximo e sua regeneração.¦Augmente le mana maximal et sa régénération.¦Erhöht das maximale Mana und seine Regeneration.
intelligence¦Inteligência¦Intelligence¦Intelligenz
intelligence.desc¦Aumenta o dano de feitiços, explosões e habilidades à distância.¦Augmente les dégâts des sorts, explosions et capacités à distance.¦Erhöht den Schaden von Zaubern, Explosionen und Fernkampffähigkeiten.
faith¦Fé¦Foi¦Glaube
faith.desc¦Reduz a recarga de todas as suas habilidades.¦Réduit le temps de recharge de toutes vos capacités.¦Verringert die Abklingzeit aller deiner Fähigkeiten.
""")

add('category.aptitudes.', """
martial¦Marcial¦Martial¦Kriegerisch
martial.short¦MAR¦MAR¦KRI
martial.desc¦Combate corpo a corpo: Berserker, Lanceiro, Espadachim e Monge.¦Corps à corps : Berserker, Lancier, Épéiste et Moine.¦Nahkampf: Berserker, Lanzer, Schwertkämpfer und Mönch.
arcane¦Arcana¦Arcanique¦Arkan
arcane.short¦ARC¦ARC¦ARK
arcane.desc¦Magia e poderes sombrios: Mago, Necromante e Elementalista.¦Magie et pouvoirs obscurs : Mage, Nécromancien et Élémentaliste.¦Magie und dunkle Kräfte: Magier, Nekromant und Elementarist.
shadow¦Sombras¦Ombre¦Schatten
shadow.short¦SOM¦OMB¦SCH
shadow.desc¦Furtividade e engano: Assassino e Metamorfo.¦Furtivité et tromperie : Assassin et Métamorphe.¦Heimlichkeit und Täuschung: Assassine und Gestaltwandler.
guardian¦Guardiões¦Gardiens¦Wächter
guardian.short¦GUA¦GAR¦WÄC
guardian.desc¦Proteção e vida: Herborista, Paladino e Druida.¦Protection et vie : Herboriste, Paladin et Druide.¦Schutz und Leben: Kräuterkundiger, Paladin und Druide.
craft¦Ofícios¦Artisanat¦Handwerk
craft.short¦OFI¦ART¦HAN
craft.desc¦Engenhosidade e comércio: Engenheiro e Mercador.¦Ingéniosité et commerce : Ingénieur et Marchand.¦Erfindungsgeist und Handel: Ingenieur und Händler.
""")

# V80: Armadura Ascendida (un único set); los textos del Vale y de la Plantilla van más abajo, en el bloque de objetos.
for piece, names in {
    'helmet': ('Elmo Ascendido', 'Casque ascendé', 'Aufgestiegener Helm'),
    'chestplate': ('Peitoral Ascendido', 'Plastron ascendé', 'Aufgestiegener Brustpanzer'),
    'leggings': ('Calças Ascendidas', 'Jambières ascendées', 'Aufgestiegener Beinschutz'),
    'boots': ('Botas Ascendidas', 'Bottes ascendées', 'Aufgestiegene Stiefel'),
}.items():
    TRANSLATIONS[f'item.aptitudes.ascended_{piece}'] = names

add('item.aptitudes.', """
berserker_axe¦Machado do Berserker¦Hache de berserker¦Berserkeraxt
arcane_staff¦Cajado Arcano¦Bâton arcanique¦Arkaner Stab
dagger¦Adaga¦Dague¦Dolch
herb_pouch¦Saquinho de Ervas¦Sachet d'herbes¦Kräuterbeutel
wrench¦Chave Inglesa¦Clé à molette¦Schraubenschlüssel
plasma_gun¦Arma de Plasma¦Fusil à plasma¦Plasmagewehr
spear¦Lança¦Lance¦Speer
katana¦Katana¦Katana¦Katana
hitscan.tooltip¦Clique direito: disparo instantâneo (%s de mana). Melhora com o nível de %s.¦Clic droit : tir instantané (%s de mana). Évolue avec le niveau de %s.¦Rechtsklick: Sofortschuss (%s Mana). Skaliert mit der Stufe von %s.
herb_pouch.tooltip¦Clique direito: cura e remove veneno. Melhora com o nível de Herborista.¦Clic droit : soigne et dissipe le poison. Évolue avec le niveau d'Herboriste.¦Rechtsklick: Heilt und entfernt Gift. Skaliert mit der Kräuterkundigenstufe.
wrench.tooltip¦Clique direito em um bloco direcional: gira 90°.¦Clic droit sur un bloc orientable : le tourne de 90°.¦Rechtsklick auf einen ausrichtbaren Block: Dreht ihn um 90°.
holy_hammer¦Martelo Sagrado¦Marteau sacré¦Heiliger Hammer
necro_tome¦Tomo Necromântico¦Grimoire nécromantique¦Nekromantischer Foliant
oak_staff¦Cajado de Carvalho¦Bâton de chêne¦Eichenstab
guild_seal¦Selo da Guilda¦Sceau de guilde¦Gildensiegel
hand_wraps¦Bandagens de Combate¦Bandages de combat¦Handbandagen
elemental_orb¦Orbe Elemental¦Orbe élémentaire¦Elementarkugel
oak_staff.tooltip¦Clique direito em um bloco: fertiliza uma área de 3×3 (%s de mana).¦Clic droit sur un bloc : fertilise une zone de 3×3 (%s de mana).¦Rechtsklick auf einen Block: Düngt einen Bereich von 3×3 (%s Mana).
guild_seal.tooltip¦Clique direito em um aldeão: reabastece as trocas (somente Mercador, recarga de 5 min).¦Clic droit sur un villageois : réapprovisionne ses échanges (Marchand uniquement, recharge de 5 min).¦Rechtsklick auf einen Dorfbewohner: Füllt seine Angebote auf (nur Händler, 5 Min. Abklingzeit).
guild_seal.not_merchant¦Somente um Mercador ativo pode usar o selo.¦Seul un Marchand actif peut utiliser le sceau.¦Nur ein aktiver Händler kann das Siegel nutzen.
elemental_orb.tooltip¦Clique direito: alterna para o próximo elemento dominado (como G). Agachado, com Relâmpago ativo no nível 3: chama a chuva.¦Clic droit : passe à l'élément maîtrisé suivant (comme G). Accroupi, avec Foudre active au niveau 3 : appelle la pluie.¦Rechtsklick: Wechselt zum nächsten gemeisterten Element (wie G). Schleichend, bei aktivem Blitz auf Stufe 3: ruft den Regen.
mastery_emblem¦Emblema de Maestria¦Emblème de maîtrise¦Meisterschaftsemblem
ultimate_core¦Núcleo Definitivo¦Noyau ultime¦Ultimativer Kern
mimic_mask¦Máscara de Mil Faces¦Masque aux mille visages¦Maske der tausend Gesichter
mimic_mask.tooltip¦Clique direito: transforma / retorna à forma humana (Metamorfo).¦Clic droit : transformation / retour à la forme humaine (Métamorphe).¦Rechtsklick: Verwandeln / menschliche Form annehmen (Gestaltwandler).
mimic_mask.not_shapeshifter¦Você precisa ter a classe Metamorfo ativa.¦Le rôle de Métamorphe doit être actif.¦Du musst die Rolle Gestaltwandler aktiviert haben.
ascended_template¦Modelo de Ascensão¦Gabarit d'ascension¦Aufstiegsvorlage
ascended_template.tooltip¦Melhora uma peça de netherita para a Armadura Ascendida.¦Améliore une pièce de netherite en Armure ascendée.¦Verbessert ein Netherit-Rüstungsteil zur Aufgestiegenen Rüstung.
ascended_template.recipe¦Mesa de ferraria: modelo + peça de netherita + Coração de Campeão.¦Table de forgeron : gabarit + pièce de netherite + Cœur de champion.¦Schmiedetisch: Vorlage + Netherit-Teil + Championherz.
ascended.set_header¦Conjunto completo (4 peças):¦Ensemble complet (4 pièces) :¦Vollständiges Set (4 Teile):
ascended.common¦−10%% de custo e de recarga; +10%% de dano de habilidades (+4%% corpo a corpo)¦−10%% de coût et de recharge ; +10%% de dégâts de compétences (+4%% au corps à corps)¦−10%% Kosten und Abklingzeit; +10%% Fähigkeitsschaden (+4%% im Nahkampf)
ascended.aspect¦Adota o aspecto da sua classe principal.¦Prend l'aspect de votre rôle principal.¦Nimmt den Aspekt deiner Hauptrolle an.
ascended.requires¦Requer as 4 peças e uma classe principal¦Nécessite les 4 pièces et un rôle principal¦Benötigt alle 4 Teile und eine Hauptrolle
soul_shard¦Fragmento de Alma¦Fragment d'âme¦Seelensplitter
estus_flask¦Frasco de Estus¦Fiole d'Estus¦Estusflakon
ether_flask¦Frasco de Éter¦Fiole d'éther¦Ätherflakon
estus_flask.tooltip¦Cura 8 de vida e concede Regeneração breve¦Rend 8 points de santé et une brève Régénération¦Heilt 8 Leben und gewährt kurz Regeneration
ether_flask.tooltip¦Restaura 40%% de mana¦Restaure 40%% de mana¦Stellt 40%% Mana wieder her
flask.charges¦Cargas: %s/%s¦Charges : %s/%s¦Ladungen: %s/%s
flask.refill¦Descanse em uma Fogueira para reabastecer¦Reposez-vous à un feu de camp pour remplir¦Raste an einem Leuchtfeuer zum Auffüllen
flask.empty¦O frasco está vazio. Descanse em uma Fogueira.¦La fiole est vide. Reposez-vous à un feu de camp.¦Der Flakon ist leer. Raste an einem Leuchtfeuer.
soul_pickaxe¦Picareta de Alma¦Pioche d'âme¦Seelenspitzhacke
soul_shovel¦Pá de Alma¦Pelle d'âme¦Seelenschaufel
soul_axe¦Machado de Alma¦Hache d'âme¦Seelenaxt
soul_hoe¦Enxada de Alma¦Houe d'âme¦Seelenhacke
soul_pickaxe.tooltip¦Agachado: minera uma área de 3×3¦Accroupi : mine une zone de 3×3¦Schleichen: Baut einen Bereich von 3×3 ab
soul_shovel.tooltip¦Agachado: escava uma área de 3×3¦Accroupi : creuse une zone de 3×3¦Schleichen: Gräbt einen Bereich von 3×3 aus
soul_axe.tooltip¦Agachado: derruba a árvore inteira¦Accroupi : abat l'arbre entier¦Schleichen: Fällt den gesamten Baum
soul_hoe.tooltip¦Colhe e replanta plantações maduras em 3×3¦Récolte et replante les cultures mûres sur 3×3¦Erntet und pflanzt reife Feldfrüchte auf 3×3 neu
rebirth_offering¦Oferenda de Renovação¦Offrande de renouveau¦Opfergabe der Erneuerung
rebirth_offering.tooltip¦Queime-a em uma Fogueira (clique direito) para trocar uma de suas classes.¦Brûlez-la à un feu de camp (clic droit) pour changer un de vos rôles.¦Verbrenne sie an einem Leuchtfeuer (Rechtsklick), um eine deiner Rollen zu wechseln.
arcane_revolver¦Revólver Arcano¦Revolver arcanique¦Arkaner Revolver
weapon_sigil¦Sigilo de Armas¦Sceau d'armes¦Waffensigil
hunting_knife¦Faca de Caça¦Couteau de chasse¦Jagdmesser
lute¦Alaúde¦Luth¦Laute
lute.tooltip¦Clique direito: aliados próximos ganham Velocidade. Carrega Harmonia.¦Clic droit : les alliés proches gagnent Vitesse. Charge l'Harmonie.¦Rechtsklick: Nahe Verbündete erhalten Schnelligkeit. Lädt Harmonie auf.
pact_talisman¦Talismã Amaldiçoado¦Talisman maudit¦Verfluchter Talisman
beast_whistle¦Apito de Feras¦Sifflet des bêtes¦Bestienpfeife
beast_whistle.tooltip¦Clique direito: chama, cura e acelera seus animais.¦Clic droit : appelle, soigne et accélère vos animaux.¦Rechtsklick: Ruft und heilt deine Tiere und beschleunigt sie.
armory_voucher¦Vale de Arsenal¦Bon d'armurerie¦Rüstkammergutschein
armory_voucher.tooltip¦Use para receber um Modelo de Ascensão.¦Utilisez-le pour recevoir un Gabarit d'ascension.¦Löse ihn gegen eine Aufstiegsvorlage ein.
armory_voucher.received¦Você recebe: %s¦Vous recevez : %s¦Du erhältst: %s
accessory.ring¦Anel¦Anneau¦Ring
accessory.amulet¦Amuleto¦Amulette¦Amulett
accessory.hint¦Equipe com a tecla Y (Acessórios).¦Équipez-le avec la touche Y (Accessoires).¦Mit Taste Y ausrüsten (Accessoires).
elite_essence¦Essência de Elite¦Essence d'élite¦Eliteessenz
champion_heart¦Coração de Campeão¦Cœur de champion¦Championsherz
ring_of_strength¦Anel da Força¦Anneau de force¦Ring der Stärke
ring_of_strength.desc¦+1.5 de dano¦+1.5 dégâts¦+1.5 Schaden
ring_of_vitality¦Anel da Vitalidade¦Anneau de vitalité¦Ring der Vitalität
ring_of_vitality.desc¦+4 de vida máxima¦+4 de santé maximale¦+4 maximales Leben
ring_of_swiftness¦Anel da Agilidade¦Anneau de vélocité¦Ring der Flinkheit
ring_of_swiftness.desc¦+8%% de velocidade¦+8%% de vitesse¦+8%% Geschwindigkeit
ring_of_mana¦Anel do Mana¦Anneau de mana¦Ring des Manas
ring_of_mana.desc¦+30 de mana máximo¦+30 de mana maximal¦+30 maximales Mana
ring_of_the_vampire¦Anel do Vampiro¦Anneau du vampire¦Ring des Vampirs
ring_of_the_vampire.desc¦5%% de roubo de vida¦5%% de vol de vie¦5%% Lebensraub
ring_of_fortune¦Anel da Fortuna¦Anneau de fortune¦Ring des Glücks
ring_of_fortune.desc¦+2 de sorte¦+2 de chance¦+2 Glück
amulet_of_the_guardian¦Amuleto do Guardião¦Amulette du gardien¦Amulett des Wächters
amulet_of_the_guardian.desc¦+3 de armadura¦+3 d'armure¦+3 Rüstung
amulet_of_the_phoenix¦Amuleto da Fênix¦Amulette du phénix¦Amulett des Phönix
amulet_of_the_phoenix.desc¦Salva da morte com metade da vida (a cada 10 min)¦Vous sauve de la mort avec la moitié de votre santé (toutes les 10 min)¦Rettet dich vor dem Tod mit halbem Leben (alle 10 Min.)
arcane_amulet¦Amuleto Arcano¦Amulette arcanique¦Arkanes Amulett
arcane_amulet.desc¦−10%% de recarga das habilidades¦−10%% de recharge des capacités¦−10%% Fähigkeitsabklingzeit
amulet_of_the_grove¦Amuleto do Bosque¦Amulette du bosquet¦Amulett des Hains
amulet_of_the_grove.desc¦Regenera 1 de vida por segundo após 5 s sem receber dano¦Régénère 1 point de santé par seconde après 5 s sans subir de dégâts¦Regeneriert 1 Leben pro Sekunde nach 5 s ohne erlittenen Schaden
hunters_trophy¦Troféu do Caçador¦Trophée du chasseur¦Jagdtrophäe
hunters_trophy.desc¦+25%% de dano contra elites e campeões¦+25%% de dégâts contre les élites et champions¦+25%% Schaden gegen Elitegegner und Champions
guide_book¦Grimório de Aptitudes¦Grimoire d'Aptitudes¦Aptitudes-Grimoire
guide_book.tooltip¦Clique direito: guia do mod (Fogueira, classes, receitas, saque…).¦Clic droit : guide du mod (feu de camp, rôles, recettes, butin…).¦Rechtsklick: Mod-Anleitung (Leuchtfeuer, Rollen, Rezepte, Beute…).
role_weapon.role¦Arma de classe: %s¦Arme de rôle : %s¦Rollenwaffe: %s
role_weapon.blade_master¦Com a classe ativa: corte colorido e +3 de recurso por golpe.¦Avec le rôle actif : balayage coloré et +3 de ressource par coup.¦Mit aktiver Rolle: farbiger Schwung und +3 Ressource pro Treffer.
role_weapon.focus¦Clique direito: disparo de %s de dano (%s de mana). Requer a classe ativa.¦Clic droit : tir à %s dégâts (%s de mana). Nécessite le rôle actif.¦Rechtsklick: Schuss mit %s Schaden (%s Mana). Erfordert die aktive Rolle.
role_weapon.needs_role¦Você precisa de %s como classe principal ou secundária.¦%s doit être votre rôle principal ou secondaire.¦Du benötigst %s als Haupt- oder Nebenrolle.
tower_core¦Núcleo do Sentinela da Torre¦Noyau de la Sentinelle de la tour¦Kern des Turmwächters
shrine_sigil¦Sigilo do Oráculo do Santuário¦Sceau de l'Oracle du sanctuaire¦Siegel des Schreinorakels
warlord_medallion¦Medalhão do Campeão do Acampamento¦Médaillon du Champion du camp¦Medaillon des Lagerchampions
eclipse_fragment¦Fragmento do Eclipse¦Fragment d'éclipse¦Finsternissplitter
eclipse_core¦Núcleo do Eclipse¦Noyau d'éclipse¦Finsterniskern
herb_petals¦Pétalas de Ervas¦Pétales d'herbes¦Kräuterblütenblätter
resonador_del_umbral¦Damnorath¦Damnorath¦Damnorath
resonador_del_umbral.tooltip¦Embrião da ruína. Uma relíquia de poder antigo. Sua vibração invoca o próprio Eclipse.¦Embryon de la ruine. Une relique d'un pouvoir ancien. Sa vibration invoque l'Éclipse elle-même.¦Embryo des Untergangs. Ein Relikt uralter Macht. Seine Schwingung ruft die Sonnenfinsternis selbst herbei.
""")

for suffix, names in {
    'mana': ('Mana', 'mana', 'Manas'),
    'frenzy': ('Frenesi', 'frénésie', 'Raserei'),
    'eclipse_veil': ('Véu do Eclipse', 'voile de l’éclipse', 'Finsternisschleiers'),
    'forest_vigor': ('Vigor da Floresta', 'vigueur sylvestre', 'Waldkraft'),
}.items():
    for kind, prefixes in {
        'potion': ('Poção de ', 'Potion de ', 'Trank '),
        'splash_potion': ('Poção Arremessável de ', 'Potion jetable de ', 'Wurftrank '),
        'lingering_potion': ('Poção Prolongada de ', 'Potion persistante de ', 'Verweiltrank '),
        'tipped_arrow': ('Flecha de ', 'Flèche de ', 'Pfeil '),
    }.items():
        german_article = 'des ' if suffix in ('mana', 'eclipse_veil') else 'der '
        portuguese = prefixes[0] + names[0]
        french = prefixes[1] + names[1]
        if suffix == 'eclipse_veil':
            portuguese = prefixes[0].removesuffix('de ') + 'do ' + names[0]
            french = prefixes[1].removesuffix('de ') + 'du ' + names[1]
        TRANSLATIONS[f'item.minecraft.{kind}.effect.aptitudes_{suffix}'] = (
            portuguese, french, prefixes[2] + german_article + names[2])

add('role.aptitudes.', """
berserker¦Berserker¦Berserker¦Berserker
berserker.desc¦Guerreiro de machado que se torna mais letal quanto mais ferido está. XP: acertar com machados.¦Guerrier à la hache, d'autant plus meurtrier qu'il est blessé. XP : frapper avec des haches.¦Axtkrieger, der mit seinen Verletzungen gefährlicher wird. EP: Treffer mit Äxten.
mage¦Arcanista¦Arcaniste¦Arkanist
mage.desc¦Magia arcana e elemental: runas, distorção do espaço e do tempo, escudos e projéteis arcanos, além de fogo, raio e gelo.¦Magie arcanique et élémentaire : runes, distorsion de l'espace et du temps, boucliers et projectiles arcaniques, plus feu, foudre et givre.¦Arkane und elementare Magie: Runen, Raum- und Zeitverzerrung, Schilde und arkane Geschosse, dazu Feuer, Blitz und Frost.
assassin¦Assassino¦Assassin¦Assassine
assassin.desc¦Furtividade, invisibilidade e ataques pelas costas. XP: acertar com a adaga.¦Furtivité, invisibilité et attaques dans le dos. XP : frapper avec la dague.¦Heimlichkeit, Unsichtbarkeit und Angriffe in den Rücken. EP: Treffer mit dem Dolch.
herbalist¦Boticário¦Apothicaire¦Apotheker
herbalist.desc¦Cura, regeneração e venenos. XP: colher plantações, flores e bagas; usar ervas.¦Soins, régénération et poisons. XP : récolter cultures, fleurs et baies ; utiliser des herbes.¦Heilung, Regeneration und Gifte. EP: Pflanzen, Blumen und Beeren ernten; Kräuter nutzen.
lancer¦Lanceiro¦Lancier¦Lanzer
lancer.desc¦Alcance e investidas devastadoras. XP: acertar com lança ou tridente.¦Allonge et charges dévastatrices. XP : frapper avec une lance ou un trident.¦Reichweite und verheerende Anstürme. EP: Treffer mit Speer oder Dreizack.
swordsman¦Duelista¦Duelliste¦Duellant
swordsman.desc¦Mestre da espada: lâmina, aparos e contra-ataques. XP: acertar com espadas.¦Maître de l'épée : tranchant, parades et ripostes. XP : frapper avec des épées.¦Schwertmeister: Klingen, Paraden und Gegenangriffe. EP: Treffer mit Schwertern.
engineer¦Engenheiro¦Ingénieur¦Ingenieur
engineer.desc¦Tecnologia prática e avançada: alcance, blindagem, baterias, propulsores e torretas. XP: redstone, máquinas, chave inglesa e arma de plasma.¦Technologie pratique et avancée : portée, blindage, batteries, propulseurs et tourelles. XP : redstone, machines, clé à molette et fusil à plasma.¦Praktische und fortschrittliche Technik: Reichweite, Panzerung, Batterien, Antriebe und Geschütztürme. EP: Redstone, Maschinen, Schraubenschlüssel und Plasmagewehr.
paladin¦Paladino¦Paladin¦Paladin
paladin.desc¦Guerreiro sagrado: pune mortos-vivos e protege aliados. XP: martelo sagrado, dano a mortos-vivos, bloqueio com escudo.¦Guerrier sacré : châtie les morts-vivants et protège les alliés. XP : marteau sacré, dégâts aux morts-vivants, blocages au bouclier.¦Heiliger Krieger: Bestraft Untote und schützt Verbündete. EP: Heiliger Hammer, Schaden gegen Untote, Blocken mit Schild.
necromancer¦Necromante¦Nécromancien¦Nekromant
necromancer.desc¦Invoca servos aliados que crescem com seu nível e drena vida. A evolução libera artes de sangue: pagar habilidades com vida, causar sangramento e, como Soberano Carmesim, evitar a morte. XP: tomo, drenagem e dano dos servos.¦Invoque des serviteurs alliés qui progressent avec votre niveau et vole la vie. L'évolution ouvre les arts du sang : payer les capacités en santé, faire saigner et, en Souverain carmin, tromper la mort. XP : grimoire, drain et dégâts des serviteurs.¦Beschwört verbündete Diener, die mit deiner Stufe wachsen, und entzieht Leben. Entwicklung schaltet Blutkünste frei: Fähigkeiten mit Leben bezahlen, Blutungen verursachen und als Purpurfürst dem Tod entgehen. EP: Foliant, Lebensentzug und Dienerschaden.
druid¦Druida¦Druide¦Druide
druid.desc¦Guardião da floresta: crescimento, raízes e forma de urso. XP: plantar mudas, reproduzir animais, usar o cajado.¦Gardien des forêts : croissance, racines et forme d'ours. XP : planter des pousses, élever des animaux, utiliser le bâton.¦Waldhüter: Wachstum, Wurzeln und Bärengestalt. EP: Setzlinge pflanzen, Tiere züchten, den Stab nutzen.
merchant¦Mercador tático¦Marchand tactique¦Taktischer Händler
merchant.desc¦Comércio e astúcia: descontos, lucro extra e subornos. XP: negociar com aldeões.¦Commerce et ruse : remises, profits supplémentaires et pots-de-vin. XP : commercer avec les villageois.¦Handel und List: Rabatte, Zusatzgewinne und Bestechung. EP: Handel mit Dorfbewohnern.
monk¦Monge¦Moine¦Mönch
monk.desc¦Artes marciais desarmadas: punhos de ferro, esquiva e meditação. XP: acertar com as mãos vazias.¦Arts martiaux à mains nues : poings de fer, esquive et méditation. XP : frapper à mains nues.¦Unbewaffnete Kampfkunst: Eisenfäuste, Ausweichen und Meditation. EP: Treffer mit bloßen Händen.
elementalist¦Xamã¦Chaman¦Schamane
elementalist.desc¦Domina até 3 dos 5 elementos (nos níveis 1, 10 e 20) e os mistura: lance com um, troque (tecla G) e lance de novo para fundi-los.¦Maîtrise jusqu'à 3 des 5 éléments (aux niveaux 1, 10 et 20) et les mélange : lancez avec l'un, changez (touche G) et relancez pour les fusionner.¦Meistert bis zu 3 der 5 Elemente (auf Stufe 1, 10 und 20) und mischt sie: Wirke mit einem, wechsle (Taste G) und wirke erneut, um sie zu verschmelzen.
shapeshifter¦Metamorfo¦Métamorphe¦Gestaltwandler
shapeshifter.desc¦Transforma-se em criaturas (desbloqueadas ao derrotá-las) e usa seus poderes. Outros jogadores veem você como a criatura. XP: usar transformações e poderes.¦Se transforme en créatures (débloquées en les vainquant) et utilise leurs pouvoirs. Les autres joueurs voient la créature. XP : transformations et pouvoirs.¦Verwandelt sich in Kreaturen (durch Besiegen freigeschaltet) und nutzt deren Kräfte. Andere Spieler sehen dich als diese Kreatur. EP: Verwandlungen und Kräfte nutzen.
gunslinger¦Mago Pistoleiro¦Mage pistolero¦Revolvermagier
gunslinger.desc¦Revólver arcano, disparos em cadeia e balas explosivas. XP: disparar o Revólver Arcano e usar suas habilidades.¦Revolver arcanique, tirs en chaîne et balles explosives. XP : tirer au Revolver arcanique et utiliser ses capacités.¦Arkaner Revolver, Kettenschüsse und explosive Geschosse. EP: Schüsse mit dem Arkanen Revolver und Fähigkeiten.
weapon_summoner¦Invocador de Armas¦Invocateur d'armes¦Waffenbeschwörer
weapon_summoner.desc¦Um arsenal de lâminas espectrais orbita você e ataca seus inimigos. XP: Sigilo de Armas e habilidades.¦Un arsenal de lames spectrales gravite autour de vous et frappe vos ennemis. XP : Sceau d'armes et capacités.¦Ein Arsenal spektraler Klingen umkreist dich und beschießt deine Feinde. EP: Waffensigil und Fähigkeiten.
hunter¦Caçador¦Chasseur¦Jäger
hunter.desc¦Marca presas, coloca armadilhas, dispara chuvas de flechas e caça com um falcão. XP: flechas e Faca de Caça.¦Marque ses proies, pose des pièges, fait pleuvoir les flèches et chasse avec un faucon. XP : flèches et Couteau de chasse.¦Markiert Beute, legt Fallen, lässt Pfeile regnen und jagt mit einem Falken. EP: Pfeile und Jagdmesser.
bard¦Bardo¦Barde¦Barde
bard.desc¦Canções de apoio em área para aliados e notas que atordoam inimigos. XP: tocar Alaúde e canções.¦Chants de soutien de zone pour les alliés et notes étourdissant les ennemis. XP : jouer du Luth et chanter.¦Unterstützende Flächenlieder für Verbündete und betäubende Töne für Feinde. EP: Laute spielen und Lieder nutzen.
warlock¦Bruxo abissal¦Sorcier abyssal¦Abyssaler Hexenmeister
warlock.desc¦Feitiçaria sombria: maldições, projéteis abissais e diabretes, alimentados pela sua vida. XP: Talismã Amaldiçoado e feitiços.¦Sorcellerie obscure : malédictions, projectiles abyssaux et diablotins, alimentés par votre vie. XP : Talisman maudit et sorts.¦Dunkle Zauberei: Flüche, Abgrundgeschosse und Wichte, gespeist durch dein Leben. EP: Verfluchter Talisman und Zauber.
tamer¦Domador¦Dompteur¦Tierbändiger
tamer.desc¦Fortalece animais domesticados e luta ao lado deles. XP: dano dos animais, Apito e habilidades.¦Renforce les animaux apprivoisés et combat à leurs côtés. XP : dégâts des animaux, Sifflet et capacités.¦Stärkt gezähmte Tiere und kämpft an ihrer Seite. EP: Tierschaden, Pfeife und Fähigkeiten.
""")

add('element.aptitudes.', """
fire¦Fogo¦Feu¦Feuer
fire.desc¦Queima inimigos. Passiva: resistência ao fogo.¦Brûle les ennemis. Passif : résistance au feu.¦Verbrennt Feinde. Passiv: Feuerresistenz.
lightning¦Relâmpago¦Foudre¦Blitz
lightning.desc¦Dano em cadeia e raios. Passiva: +3% de velocidade por grau.¦Dégâts en chaîne et éclairs. Passif : +3% de vitesse par rang.¦Kettenschaden und Blitze. Passiv: +3% Geschwindigkeit pro Rang.
earth¦Terra¦Terre¦Erde
earth.desc¦Lança inimigos no ar. Passiva: +1 de armadura por grau.¦Projette les ennemis en l'air. Passif : +1 d'armure par rang.¦Schleudert Feinde in die Luft. Passiv: +1 Rüstung pro Rang.
wind¦Vento¦Vent¦Wind
wind.desc¦Recuo forte e levitação. Passiva: +3 blocos de queda segura por grau.¦Fort recul et lévitation. Passif : +3 blocs de chute amortie par rang.¦Starker Rückstoß und Schweben. Passiv: +3 Blöcke sichere Fallhöhe pro Rang.
water¦Água¦Eau¦Wasser
water.desc¦Dano curativo e curas em área. Passiva: respiração aquática (e nado rápido a partir do grau 2).¦Dégâts curatifs et soins de zone. Passif : respiration aquatique (et nage rapide dès le rang 2).¦Heilender Schaden und Flächenheilung. Passiv: Wasseratmung (und schnelles Schwimmen ab Rang 2).
shadow¦Sombra¦Ombre¦Schatten
shadow.desc¦Decomposição, cegueira e invisibilidade. Passiva: visão noturna no escuro.¦Wither, cécité et invisibilité. Passif : vision nocturne dans l'obscurité.¦Ausdörrung, Blindheit und Unsichtbarkeit. Passiv: Nachtsicht im Dunkeln.
light¦Luz¦Lumière¦Licht
light.desc¦Dano dobrado contra mortos-vivos e marca inimigos; a explosão cura aliados. Passiva: imunidade a Cegueira e Escuridão.¦Double les dégâts aux morts-vivants et marque les ennemis ; l'explosion soigne les alliés. Passif : immunité à Cécité et Ténèbres.¦Doppelter Schaden gegen Untote und markiert Feinde; der Ausbruch heilt Verbündete. Passiv: immun gegen Blindheit und Dunkelheit.
fire.1¦Brasas¦Braises¦Glut
fire.2¦Labareda¦Flambée¦Lohe
fire.3¦Supernova¦Supernova¦Supernova
fire.combat¦seus golpes causam 10%% a mais de dano a inimigos em chamas.¦vos coups infligent 10 %% de dégâts en plus aux ennemis en feu.¦deine Treffer verursachen 10 %% mehr Schaden an brennenden Gegnern.
fire.utility¦20%% de chance de o minério de ferro, cobre ou ouro cair já fundido; blocos de magma e fogueiras não ferem você.¦20 %% de chances que le minerai de fer, de cuivre ou d'or tombe déjà fondu ; les blocs de magma et les feux de camp ne vous blessent pas.¦20 %% Chance, dass Eisen-, Kupfer- oder Golderz bereits geschmolzen fällt; Magmablöcke und Lagerfeuer verletzen dich nicht.
water.1¦Maré¦Marée¦Flut
water.2¦Maremoto¦Raz-de-marée¦Flutwelle
water.3¦Oceano¦Océan¦Ozean
water.combat¦acertar quando você ou o inimigo está molhado cura 1 de vida (recarga de 4 s).¦frapper quand vous ou l'ennemi êtes mouillé vous rend 1 point de vie (recharge de 4 s).¦triffst du, während du oder der Gegner nass ist, heilst du 1 Leben (4 s Abklingzeit).
water.utility¦você respira debaixo d'água e recupera 1 de vida a cada 5 s na chuva.¦vous respirez sous l'eau et récupérez 1 point de vie toutes les 5 s sous la pluie.¦du atmest unter Wasser und erhältst im Regen alle 5 s 1 Leben zurück.
wind.1¦Vendaval¦Bourrasque¦Sturmwind
wind.2¦Tornado¦Tornade¦Tornado
wind.3¦Furacão¦Ouragan¦Hurrikan
wind.combat¦+10%% de velocidade por 3 s após lançar uma habilidade.¦+10 %% de vitesse pendant 3 s après avoir lancé une capacité.¦+10 %% Tempo für 3 s nach dem Wirken einer Fähigkeit.
wind.utility¦+10%% de velocidade fora de combate; agache ao cair para descer devagar e sofrer metade do dano de queda.¦+10 %% de vitesse hors combat ; accroupissez-vous en tombant pour descendre lentement et subir la moitié des dégâts de chute.¦+10 %% Tempo außerhalb des Kampfes; schleiche im Fallen, um langsam zu sinken und nur halben Fallschaden zu nehmen.
lightning.1¦Clarão¦Éclair¦Blitzschlag
lightning.2¦Trovão¦Tonnerre¦Donner
lightning.3¦Tempestade¦Orage¦Gewitter
lightning.combat¦seus golpes têm 15%% de chance de saltar para outro inimigo a até 4 blocos com metade do dano.¦vos coups ont 15 %% de chances de sauter vers un autre ennemi à 4 blocs pour la moitié des dégâts.¦deine Treffer springen mit 15 %% Chance auf einen weiteren Gegner im Umkreis von 4 Blöcken über und verursachen halben Schaden.
lightning.utility¦uma vez por dia, chame a chuva: com Relâmpago ativo, agache e use o Orbe Elemental.¦une fois par jour, appelez la pluie : avec Foudre active, accroupissez-vous et utilisez l'Orbe élémentaire.¦einmal pro Tag rufst du den Regen: Schleiche bei aktivem Blitz und benutze die Elementarkugel.
earth.1¦Tremor¦Secousse¦Beben
earth.2¦Terremoto¦Séisme¦Erdbeben
earth.3¦Gaia¦Gaïa¦Gaia
earth.combat¦+2 de armadura enquanto pisa em solo natural.¦+2 d'armure tant que vous marchez sur un sol naturel.¦+2 Rüstung, solange du auf natürlichem Boden stehst.
earth.utility¦você minera 15%% mais rápido com a picareta, e as plantações próximas crescem um pouco antes.¦vous minez 15 %% plus vite à la pioche et les cultures proches poussent un peu plus tôt.¦du baust mit der Spitzhacke 15 %% schneller ab, und Pflanzen in der Nähe wachsen etwas früher.
light.1¦Alvorada¦Aube¦Morgenlicht
light.2¦Resplendor¦Éclat¦Glanz
light.3¦Sol¦Soleil¦Sonne
light.combat¦cada habilidade que você lança cura 1 de vida sua e dos aliados a até 6 blocos.¦chaque capacité lancée vous rend 1 point de vie, ainsi qu'aux alliés à 6 blocs.¦jede gewirkte Fähigkeit heilt dich und Verbündete im Umkreis von 6 Blöcken um 1 Leben.
light.utility¦você é imune a Cegueira e Escuridão.¦vous êtes immunisé contre Cécité et Ténèbres.¦du bist immun gegen Blindheit und Dunkelheit.
shadow.1¦Penumbra¦Pénombre¦Halbschatten
shadow.2¦Eclipse (Sombra)¦Éclipse (Ombre)¦Finsternis (Schatten)
shadow.3¦Vazio¦Néant¦Leere
shadow.combat¦seus golpes pelas costas causam 10%% a mais de dano.¦vos coups dans le dos infligent 10 %% de dégâts en plus.¦deine Treffer von hinten verursachen 10 %% mehr Schaden.
shadow.utility¦você enxerga no escuro, e as criaturas o detectam a uma distância 40%% menor.¦vous voyez dans le noir et les créatures vous repèrent à une distance réduite de 40 %%.¦du siehst im Dunkeln, und Kreaturen bemerken dich erst auf 40 %% kürzere Entfernung.
""")

add('', """
entity.aptitudes.turret¦Torreta¦Tourelle¦Geschützturm
entity.aptitudes.minion¦Servo de %s¦Serviteur de %s¦Diener von %s
entity.aptitudes.spirit_wolf¦Lobo Espiritual¦Loup spirituel¦Geisterwolf
block.aptitudes.bonfire¦Fogueira¦Feu de camp¦Leuchtfeuer
block.aptitudes.guild_desk¦Mesa da Guilda¦Table de guilde¦Gildentisch
entity.minecraft.villager.guildmaster¦Mestre da Guilda¦Maître de guilde¦Gildenmeister
entity.minecraft.villager.aptitudes.guildmaster¦Mestre da Guilda¦Maître de guilde¦Gildenmeister
container.aptitudes.guild_desk¦Mesa da Guilda¦Table de guilde¦Gildentisch
container.aptitudes.guild_desk.result¦Resultado¦Résultat¦Ergebnis
block.aptitudes.contract_board¦Quadro de Contratos¦Tableau de contrats¦Auftragstafel
container.aptitudes.contract_board¦Quadro de Contratos¦Tableau de contrats¦Auftragstafel
effect.aptitudes.mana¦Recuperação de Mana¦Récupération de mana¦Manawiederherstellung
effect.aptitudes.frenzy¦Frenesi¦Frénésie¦Raserei
effect.aptitudes.eclipse_veil¦Véu do Eclipse¦Voile de l'éclipse¦Finsternisschleier
""")

add('stat.aptitudes.', """
health¦Vida¦Santé¦Leben
damage¦Dano¦Dégâts¦Schaden
attack_speed¦Velocidade de ataque¦Vitesse d'attaque¦Angriffstempo
armor¦Armadura¦Armure¦Rüstung
movement_speed¦Velocidade¦Vitesse¦Bewegungstempo
knockback_resistance¦Res. a recuo¦Rés. au recul¦Rückstoßres.
toughness¦Robustez¦Robustesse¦Rüstungshärte
luck¦Sorte¦Chance¦Glück
mana¦Mana máximo¦Mana maximal¦Max. Mana
spell_damage¦Dano mágico %%¦Dégâts magiques %%¦Zauberschaden %%
cooldown_reduction¦Red. de recarga %%¦Réduc. de recharge %%¦Abklingzeitverk. %%
""")

add('resource.aptitudes.', """
fury¦Fúria¦Fureur¦Zorn
focus¦Concentração¦Concentration¦Fokus
combo¦Combo¦Combo¦Kombo
sap¦Seiva¦Sève¦Saft
charge¦Carga¦Charge¦Ladung
momentum¦Ímpeto¦Élan¦Schwung
rhythm¦Ritmo¦Rythme¦Rhythmus
devotion¦Devoção¦Dévotion¦Hingabe
blood¦Sangue¦Sang¦Blut
verdance¦Verdejância¦Verdure¦Grünkraft
gold¦Ouro¦Or¦Gold
chi¦Chi¦Chi¦Chi
resonance¦Ressonância¦Résonance¦Resonanz
essence¦Essência¦Essence¦Essenz
cylinder¦Tambor¦Barillet¦Trommel
arsenal¦Arsenal¦Arsenal¦Arsenal
tracking¦Rastreamento¦Pistage¦Fährtensuche
harmony¦Harmonia¦Harmonie¦Harmonie
corruption¦Corrupção¦Corruption¦Verderbnis
bond¦Laço¦Lien¦Bindung
""")

add('skillbonus.aptitudes.', """
break_speed¦+%s%% de velocidade de quebra¦+%s%% de vitesse de minage¦+%s%% Abbaugeschwindigkeit
armor¦+%s de armadura¦+%s d'armure¦+%s Rüstung
knockback_resistance¦+%s%% de res. a recuo¦+%s%% de rés. au recul¦+%s%% Rückstoßres.
max_health¦+%s de vida máxima¦+%s de santé maximale¦+%s maximales Leben
double_harvest¦%s%% de colheita dupla¦%s%% de récolte double¦%s%% doppelte Ernte
luck¦+%s de sorte¦+%s de chance¦+%s Glück
double_catch¦%s%% de pesca dupla¦%s%% de prise double¦%s%% doppelter Fang
enchant_refund¦%s%% de restituição de níveis¦%s%% de remboursement de niveaux¦%s%% Stufenerstattung
max_mana¦+%s de mana máximo¦+%s de mana maximal¦+%s maximales Mana
melee_damage¦+%s%% de dano corpo a corpo¦+%s%% de dégâts de mêlée¦+%s%% Nahkampfschaden
arrow_damage¦+%s%% de dano de flechas¦+%s%% de dégâts des flèches¦+%s%% Pfeilschaden
toughness¦+%s de robustez¦+%s de robustesse¦+%s Rüstungshärte
explosion_resistance¦+%s%% de res. a explosões¦+%s%% de rés. aux explosions¦+%s%% Explosionsres.
movement_speed¦+%s%% de velocidade¦+%s%% de vitesse¦+%s%% Geschwindigkeit
safe_fall¦+%s blocos de queda segura¦+%s blocs de chute amortie¦+%s Blöcke sichere Fallhöhe
""")

add('hud.aptitudes.', """
mana¦Mana %s/%s¦Mana %s/%s¦Mana %s/%s
element¦Elemento: %s¦Élément : %s¦Element: %s
combo.finisher¦FINALIZAÇÃO!¦COUP FINAL !¦ABSCHLUSS!
combo.ready¦finalização pronta¦coup final prêt¦Abschluss bereit
""")

add('title.aptitudes.', """
berserker.1¦Senhor da Guerra¦Seigneur de guerre¦Kriegsherr
berserker.2¦Avatar da Ira¦Avatar de la colère¦Avatar des Zorns
mage.1¦Arquimago¦Archimage¦Erzmagier
mage.2¦Soberano Arcano¦Souverain arcanique¦Arkaner Herrscher
assassin.1¦Mestre das Sombras¦Maître des ombres¦Schattenmeister
assassin.2¦Ceifador Silencioso¦Faucheur silencieux¦Stiller Schnitter
herbalist.1¦Alquimista Verde¦Alchimiste vert¦Grüner Alchemist
herbalist.2¦Guardião do Éden¦Gardien de l'Éden¦Wächter Edens
engineer.1¦Mestre Engenheiro¦Maître ingénieur¦Meisteringenieur
engineer.2¦Arquiteto do Amanhã¦Architecte de demain¦Architekt von morgen
lancer.1¦Lanceiro Real¦Lancier royal¦Königlicher Lanzer
lancer.2¦Lança Celeste¦Lance céleste¦Himmelslanze
swordsman.1¦Mestre das Lâminas¦Maître des lames¦Klingenmeister
swordsman.2¦Santo da Espada¦Saint de l'épée¦Schwertheiliger
paladin.1¦Cruzado¦Croisé¦Kreuzritter
paladin.2¦Rei Eterno¦Roi éternel¦Ewiger König
necromancer.1¦Nobre do Sangue¦Noble du sang¦Blutadliger
necromancer.2¦Soberano Carmesim¦Souverain carmin¦Purpurfürst
druid.1¦Arquidruida¦Archidruide¦Erzdruide
druid.2¦Espírito da Floresta¦Esprit de la forêt¦Geist des Waldes
merchant.1¦Magnata¦Magnat¦Magnat
merchant.2¦Senhor da Fortuna¦Seigneur de la fortune¦Herr des Glücks
monk.1¦Grão-Mestre¦Grand maître¦Großmeister
monk.2¦Iluminado¦Éveillé¦Erleuchteter
elementalist.1¦Arquimago Elemental¦Archimage élémentaire¦Elementarer Erzmagier
elementalist.2¦Senhor dos Elementos¦Seigneur des éléments¦Herr der Elemente
shapeshifter.1¦Metamorfo¦Métamorphe¦Metamorph
shapeshifter.2¦Quimera Primordial¦Chimère primordiale¦Urchimäre
gunslinger.1¦Pistoleiro Rúnico¦Pistolero runique¦Runenrevolverheld
gunslinger.2¦Lenda do Oeste Arcano¦Légende de l'Ouest arcanique¦Legende des arkanen Westens
weapon_summoner.1¦Senhor das Lâminas¦Seigneur des lames¦Herr der Klingen
weapon_summoner.2¦Arsenal Vivo¦Arsenal vivant¦Lebendes Arsenal
hunter.1¦Mestre Caçador¦Maître chasseur¦Meisterjäger
hunter.2¦Senhor da Caça¦Seigneur de la chasse¦Herr der Jagd
bard.1¦Mestre de Capela¦Maître de chapelle¦Kapellmeister
bard.2¦Voz dos Deuses¦Voix des dieux¦Stimme der Götter
warlock.1¦Arquibruxo¦Archisorcier¦Erzhexenmeister
warlock.2¦Arauto do Abismo¦Héraut de l'abîme¦Herold des Abgrunds
tamer.1¦Senhor das Feras¦Seigneur des bêtes¦Herr der Bestien
tamer.2¦Rei da Matilha¦Roi de la meute¦König des Rudels
skill_up¦%s nível %s!¦%s niveau %s !¦%s Stufe %s!
skill_up_sub¦Sua habilidade melhora¦Votre compétence progresse¦Deine Fertigkeit verbessert sich
milestone¦✦ Marco: %s ✦¦✦ Palier : %s ✦¦✦ Meilenstein: %s ✦
""")

add('item.aptitudes.', """
berserker_weapon_master¦Machado do Senhor da Guerra¦Hache du seigneur de guerre¦Axt des Kriegsherrn
assassin_weapon_master¦Adaga do Mestre das Sombras¦Dague du maître des ombres¦Dolch des Schattenmeisters
herbalist_weapon_master¦Foice do Alquimista Verde¦Faucille de l'alchimiste vert¦Sichel des grünen Alchemisten
lancer_weapon_master¦Lança do Lanceiro Real¦Lance du lancier royal¦Lanze des königlichen Lanzers
swordsman_weapon_master¦Katana do Mestre das Lâminas¦Katana du maître des lames¦Katana des Klingenmeisters
paladin_weapon_master¦Martelo do Cruzado¦Marteau du croisé¦Hammer des Kreuzritters
merchant_weapon_master¦Florete do Magnata¦Rapière du magnat¦Rapier des Magnaten
monk_weapon_master¦Cajado do Grão-Mestre¦Bâton du grand maître¦Stab des Großmeisters
shapeshifter_weapon_master¦Garras do Metamorfo¦Griffes du métamorphe¦Klauen des Metamorphs
weapon_summoner_weapon_master¦Lâmina do Senhor das Lâminas¦Lame du seigneur des lames¦Klinge des Klingenherrn
hunter_weapon_master¦Facão do Mestre Caçador¦Machette du maître chasseur¦Machete des Meisterjägers
tamer_weapon_master¦Chicote do Senhor das Feras¦Fouet du seigneur des bêtes¦Peitsche des Bestienherrn
mage_weapon_master¦Varinha do Arquimago¦Baguette de l'archimage¦Zauberstab des Erzmagiers
engineer_weapon_master¦Canhão do Mestre Engenheiro¦Canon du maître ingénieur¦Kanone des Meisteringenieurs
necromancer_weapon_master¦Cetro do Nobre do Sangue¦Sceptre du noble du sang¦Zepter des Blutadligen
druid_weapon_master¦Cajado do Arquidruida¦Bâton de l'archidruide¦Stab des Erzdruiden
elementalist_weapon_master¦Orbe do Arquimago Elemental¦Orbe de l'archimage élémentaire¦Kugel des elementaren Erzmagiers
gunslinger_weapon_master¦Revólver do Pistoleiro Rúnico¦Revolver du pistolero runique¦Revolver des Runenrevolverhelden
bard_weapon_master¦Harpa do Mestre de Capela¦Harpe du maître de chapelle¦Harfe des Kapellmeisters
warlock_weapon_master¦Crânio do Arquibruxo¦Crâne de l'archisorcier¦Schädel des Erzhexenmeisters
sunset_astrolabe¦Astrolábio do Crepúsculo¦Astrolabe du Crépuscule¦Astrolabium der Abenddämmerung
sunset_astrolabe.tooltip¦Consumido na Fogueira para convocar o Eclipse (apenas operadores ou líder do grupo). Compartilha a espera com Damnorath.¦Consommé au Feu de camp pour invoquer l'Éclipse (opérateurs ou chef de groupe uniquement). Partage son délai d'attente avec Damnorath.¦Wird am Lagerfeuer verbraucht, um die Finsternis zu beschwören (nur Operatoren oder Gruppenleiter). Teilt die Wartezeit mit Damnorath.
""")

add('trial.aptitudes.', """
weapon_kills¦Abates com a arma da classe: %s/%s¦Éliminations avec l'arme du rôle : %s/%s¦Tötungen mit der Rollenwaffe: %s/%s
undead_kills¦Mortos-vivos derrotados: %s/%s¦Morts-vivants vaincus : %s/%s¦Getötete Untote: %s/%s
souls¦Almas colhidas (mortes próximas): %s/%s¦Âmes récoltées (morts proches) : %s/%s¦Geerntete Seelen (nahe Tode): %s/%s
ability_uses¦Usos de habilidades da classe: %s/%s¦Utilisations de capacités du rôle : %s/%s¦Nutzungen von Rollenfähigkeiten: %s/%s
role_actions¦Ações da classe: %s/%s¦Actions du rôle : %s/%s¦Rollenaktionen: %s/%s
""")

add('form.aptitudes.', """
creeper¦Creeper¦Creeper¦Creeper
creeper.desc¦Poder: explode sem morrer (quebra blocos se o servidor permitir). Desbloqueio: derrotar 10.¦Pouvoir : exploser sans mourir (détruit les blocs si le serveur l'autorise). Déblocage : en vaincre 10.¦Kraft: Explodieren ohne zu sterben (zerstört Blöcke, falls erlaubt). Freischalten: 10 besiegen.
enderman¦Enderman¦Enderman¦Enderman
enderman.desc¦Visão noturna. Poder: teleporte de 20-28 blocos. Desbloqueio: derrotar 10.¦Vision nocturne. Pouvoir : téléportation de 20-28 blocs. Déblocage : en vaincre 10.¦Nachtsicht. Kraft: 20-28 Blöcke teleportieren. Freischalten: 10 besiegen.
spider¦Aranha¦Araignée¦Spinne
spider.desc¦Visão noturna. Poder: mordida venenosa. Desbloqueio: derrotar 10.¦Vision nocturne. Pouvoir : morsure venimeuse. Déblocage : en vaincre 10.¦Nachtsicht. Kraft: Giftbiss. Freischalten: 10 besiegen.
blaze¦Blaze¦Blaze¦Lohe
blaze.desc¦Resistência ao fogo. Poder: 3 bolas de fogo. Desbloqueio: derrotar 10.¦Résistance au feu. Pouvoir : 3 boules de feu. Déblocage : en vaincre 10.¦Feuerresistenz. Kraft: 3 Feuerbälle. Freischalten: 10 besiegen.
bat¦Morcego¦Chauve-souris¦Fledermaus
bat.desc¦Visão noturna; queda lenta ao agachar. Poder: voo curto guiado pelo olhar. Desbloqueio: derrotar 5.¦Vision nocturne ; chute lente accroupi. Pouvoir : vol bref dirigé par le regard. Déblocage : en vaincre 5.¦Nachtsicht; langsamer Fall beim Schleichen. Kraft: kurzer Flug in Blickrichtung. Freischalten: 5 besiegen.
slime¦Slime¦Slime¦Schleim
slime.desc¦Sem dano de queda. Poder: supersalto. Desbloqueio: derrotar 10.¦Aucun dégât de chute. Pouvoir : super saut. Déblocage : en vaincre 10.¦Kein Fallschaden. Kraft: Supersprung. Freischalten: 10 besiegen.
chicken¦Galinha¦Poule¦Huhn
chicken.desc¦Queda lenta. Poder: rajada de ovos (pegadinha). Desbloqueio: derrotar 10.¦Chute lente. Pouvoir : barrage d'œufs (farce). Déblocage : en vaincre 10.¦Langsamer Fall. Kraft: Eiersalve (Streich). Freischalten: 10 besiegen.
iron_golem¦Golem de Ferro¦Golem de fer¦Eisengolem
iron_golem.desc¦Resistência, mas menor velocidade. Poder: golpe no chão. Desbloqueio: derrotar 3.¦Résistance, mais plus lent. Pouvoir : frappe au sol. Déblocage : en vaincre 3.¦Resistenz, aber langsamer. Kraft: Bodenschlag. Freischalten: 3 besiegen.
witch¦Bruxa¦Sorcière¦Hexe
witch.desc¦Imunidade a veneno. Poder: maldição (veneno, lentidão, fraqueza). Desbloqueio: derrotar 10.¦Immunité au poison. Pouvoir : malédiction (poison, lenteur, faiblesse). Déblocage : en vaincre 10.¦Immun gegen Gift. Kraft: Fluch (Gift, Langsamkeit, Schwäche). Freischalten: 10 besiegen.
villager¦Aldeão¦Villageois¦Dorfbewohner
villager.desc¦Disfarce perfeito para pegadinhas. Poder: fuga (Velocidade III). Desbloqueio: Metamorfo nível 5.¦Déguisement idéal pour les farces. Pouvoir : fuite (Vitesse III). Déblocage : Métamorphe niveau 5.¦Perfekte Tarnung für Streiche. Kraft: Flucht (Schnelligkeit III). Freischalten: Gestaltwandler Stufe 5.
warden¦Defensor¦Warden¦Warden
warden.desc¦Somente com a habilidade definitiva.¦Uniquement avec la capacité ultime.¦Nur mit der ultimativen Fähigkeit.
""")

add('aptitudes.role.', """
levelup¦%s alcançou o nível %s! (+%s ponto(s) de árvore)¦%s atteint le niveau %s ! (+%s point(s) d'arbre)¦%s hat Stufe %s erreicht! (+%s Baumpunkt(e))
tree_reset¦Seus pontos da árvore de %s foram restituídos porque as regras mudaram.¦Vos points d'arbre de %s ont été remboursés, car les règles ont changé.¦Deine Baumpunkte für %s wurden erstattet, weil sich die Regeln geändert haben.
primary_short¦[Principal]¦[Principal]¦[Hauptrolle]
secondary_short¦[Secundária]¦[Secondaire]¦[Nebenrolle]
upgrade.unknown_node¦Nó desconhecido.¦Nœud inconnu.¦Unbekannter Knoten.
upgrade.role_not_active¦Essa classe não é sua principal nem secundária.¦Ce rôle n'est ni votre principal ni votre secondaire.¦Diese Rolle ist weder deine Haupt- noch deine Nebenrolle.
upgrade.max_rank¦Esse nó já está no grau máximo.¦Ce nœud est déjà au rang maximal.¦Dieser Knoten hat bereits den höchsten Rang.
upgrade.level_too_low¦O nível da sua classe é baixo demais para o próximo grau.¦Le niveau du rôle est trop bas pour le rang suivant.¦Deine Rollenstufe ist für den nächsten Rang zu niedrig.
upgrade.missing_prerequisite¦Aprenda o nó anterior primeiro.¦Apprenez d'abord le nœud précédent.¦Erlerne zuerst den vorherigen Knoten.
upgrade.no_points¦Não restam pontos de árvore nessa classe.¦Aucun point d'arbre restant pour ce rôle.¦Keine Baumpunkte für diese Rolle übrig.
equipped¦%s equipado no espaço %s¦%s équipé dans l'emplacement %s¦%s auf Platz %s ausgerüstet
needs_ritual¦Para substituir uma classe escolhida, queime uma Oferenda de Renovação em uma Fogueira.¦Pour remplacer un rôle choisi, brûlez une Offrande de renouveau à un feu de camp.¦Verbrenne eine Opfergabe der Erneuerung an einem Leuchtfeuer, um eine gewählte Rolle zu ersetzen.
rebirth_granted¦A Fogueira aceita sua oferenda. Você pode trocar uma de suas classes.¦Le feu de camp accepte votre offrande. Vous pouvez changer un de vos rôles.¦Das Leuchtfeuer nimmt deine Opfergabe an. Du darfst eine deiner Rollen wechseln.
upgrade.legend_taken¦Outro jogador do servidor já possui esta lendária.¦Un autre joueur du serveur possède déjà cette légendaire.¦Ein anderer Spieler auf dem Server besitzt diese legendäre Fähigkeit bereits.
upgrade.legend_limit¦Você já possui outra lendária (uma por jogador).¦Vous possédez déjà une autre légendaire (une par joueur).¦Du besitzt bereits eine andere legendäre Fähigkeit (eine pro Spieler).
""")

add('aptitudes.ability.', """
no_primary¦Você não tem classe principal. Pressione J para escolher.¦Vous n'avez pas de rôle principal. Appuyez sur J pour en choisir un.¦Du hast keine Hauptrolle. Drücke J, um eine zu wählen.
no_secondary¦Você não tem classe secundária. Pressione J para escolher.¦Vous n'avez pas de rôle secondaire. Appuyez sur J pour en choisir un.¦Du hast keine Nebenrolle. Drücke J, um eine zu wählen.
not_learned¦Você ainda não aprendeu essa habilidade.¦Vous n'avez pas encore appris cette capacité.¦Du hast diese Fähigkeit noch nicht erlernt.
cooldown¦%s estará pronta em %s s.¦%s sera prête dans %s s.¦%s ist in %s s bereit.
no_energy¦Mana insuficiente (requer %s).¦Mana insuffisant (%s requis).¦Nicht genug Mana (%s benötigt).
no_effect¦Sem alvo ou espaço para usar.¦Aucune cible ou pas assez de place.¦Kein Ziel oder nicht genug Platz.
no_ultimate¦Você precisa de uma classe no estágio Definitivo para usar uma habilidade definitiva.¦Un rôle au stade Ultime est nécessaire pour utiliser une capacité ultime.¦Du benötigst eine Rolle auf Stufe Ultimativ für eine ultimative Fähigkeit.
no_blood¦Vida insuficiente para magia de sangue (custo: %s).¦Santé insuffisante pour la magie du sang (coût : %s).¦Nicht genug Leben für Blutmagie (Kosten: %s).
no_signature¦Você precisa de uma classe Mestre (com uma característica ativa) para usar Z.¦Un rôle au stade Maître (avec une signature active) est nécessaire pour utiliser Z.¦Du benötigst eine Meisterrolle (mit aktiver Signatur), um Z zu nutzen.
""")

add('aptitudes.element.', """
switched¦Elemento ativo: %s¦Élément actif : %s¦Aktives Element: %s
not_elementalist¦Xamã deve ser sua classe principal ou secundária.¦Chaman doit être votre rôle principal ou secondaire.¦Schamane muss deine Haupt- oder Nebenrolle sein.
already_mastered¦Você já domina esse elemento.¦Vous maîtrisez déjà cet élément.¦Du meisterst dieses Element bereits.
no_slot¦Você ainda não pode dominar outro elemento (níveis 1, 10 e 20; Luz e Sombra: 40 e 50).¦Vous ne pouvez pas encore maîtriser un autre élément (niveaux 1, 10 et 20 ; Lumière et Ombre : 40 et 50).¦Du kannst noch kein weiteres Element meistern (Stufen 1, 10 und 20; Licht und Schatten: 40 und 50).
unavailable¦Você não pode escolher esse elemento.¦Vous ne pouvez pas choisir cet élément.¦Dieses Element kannst du nicht wählen.
no_swaps¦Você não tem mais trocas de elemento. Ganha uma a cada 5 níveis.¦Il ne vous reste aucun échange d'élément. Vous en gagnez un tous les 5 niveaux.¦Du hast keine Elementwechsel mehr. Du erhältst alle 5 Stufen einen.
swapped¦%s trocado por %s. Trocas restantes: %s¦%s remplacé par %s. Échanges restants : %s¦%s durch %s ersetzt. Verbleibende Wechsel: %s
evolved¦%s evolui para %s!¦%s évolue en %s !¦%s entwickelt sich zu %s!
technique_locked¦A técnica precisa de %s no nível 3.¦La technique demande %s au niveau 3.¦Die Technik braucht %s auf Stufe 3.
rain_called¦O céu responde: começa a chover.¦Le ciel répond : il se met à pleuvoir.¦Der Himmel antwortet: Es beginnt zu regnen.
rain_used¦Você já chamou a chuva hoje.¦Vous avez déjà appelé la pluie aujourd'hui.¦Du hast den Regen heute schon gerufen.
rain_unavailable¦Você não pode chamar a chuva aqui agora.¦Vous ne pouvez pas appeler la pluie ici pour l'instant.¦Du kannst den Regen hier gerade nicht rufen.
""")

add('aptitudes.evolve.', """
role_not_active¦Você só pode evoluir sua classe principal ou secundária.¦Vous ne pouvez faire évoluer que votre rôle principal ou secondaire.¦Du kannst nur deine Haupt- oder Nebenrolle entwickeln.
max_tier¦Esta classe já está na forma definitiva.¦Ce rôle est déjà sous sa forme ultime.¦Diese Rolle hat bereits ihre ultimative Form.
level_too_low¦O nível da sua classe é baixo demais para evoluir.¦Le niveau du rôle est trop bas pour évoluer.¦Deine Rollenstufe ist zum Entwickeln zu niedrig.
trial_incomplete¦Você ainda não concluiu a prova de maestria.¦Vous n'avez pas encore terminé l'épreuve de maîtrise.¦Du hast die Meisterprüfung noch nicht abgeschlossen.
no_boss¦Você deve derrotar um chefe (Wither, Dragão ou Defensor) com esta classe ativa.¦Vous devez vaincre un boss (Wither, Dragon ou Warden) avec ce rôle actif.¦Du musst einen Boss (Wither, Drache oder Warden) mit dieser aktiven Rolle besiegen.
missing_item¦Você precisa do item de evolução no inventário.¦L'objet d'évolution doit être dans votre inventaire.¦Du benötigst den Entwicklungsgegenstand im Inventar.
trial_done¦Prova de maestria de %s concluída!¦Épreuve de maîtrise de %s terminée !¦Meisterprüfung für %s abgeschlossen!
boss_done¦Feito de chefe registrado para %s!¦Exploit de boss enregistré pour %s !¦Bossleistung für %s vermerkt!
broadcast¦%s evoluiu para %s!¦%s a évolué en %s !¦%s hat sich zu %s entwickelt!
""")

add('aptitudes.', """
blood.immortality¦Imortalidade Carmesim! O sangue impede sua morte.¦Immortalité carmin ! Le sang vous refuse la mort.¦Purpurunsterblichkeit! Das Blut verweigert dir den Tod.
casino.jackpot¦🎰 PRÊMIO MÁXIMO! Esmeraldas, Sorte e Herói da Vila.¦🎰 GROS LOT ! Émeraudes, Chance et Héros du village.¦🎰 JACKPOT! Smaragde, Glück und Held des Dorfes.
casino.power¦🎰 A fortuna concede poder.¦🎰 La fortune vous accorde du pouvoir.¦🎰 Das Glück verleiht dir Macht.
casino.heal¦🎰 Cura completa.¦🎰 Soin complet.¦🎰 Vollständige Heilung.
casino.gold¦🎰 Chuva de ouro!¦🎰 Pluie d'or !¦🎰 Goldregen!
casino.curse¦🎰 O azar recai sobre seus inimigos.¦🎰 La malchance frappe vos ennemis.¦🎰 Das Pech trifft deine Feinde.
casino.house¦🎰 A casa vence…¦🎰 La maison gagne…¦🎰 Die Bank gewinnt…
morph.unlocked¦Forma desbloqueada: %s!¦Forme débloquée : %s !¦Form freigeschaltet: %s!
morph.locked¦Você ainda não desbloqueou a forma %s.¦Vous n'avez pas encore débloqué la forme %s.¦Du hast die Form %s noch nicht freigeschaltet.
morph.exhausted¦Sem mana: você retorna à forma humana.¦Plus de mana : vous reprenez forme humaine.¦Kein Mana mehr: Du nimmst wieder menschliche Form an.
signature.beacon_set¦Sinalizador definido. Use a habilidade novamente para voltar aqui.¦Balise placée. Utilisez à nouveau la capacité pour revenir ici.¦Signalpunkt gesetzt. Nutze die Fähigkeit erneut, um hierher zurückzukehren.
signature.forest_rebirth¦A floresta traz você de volta à vida!¦La forêt vous ramène à la vie !¦Der Wald bringt dich ins Leben zurück!
levelup_skill¦%s alcançou o nível %s!¦%s atteint le niveau %s !¦%s hat Stufe %s erreicht!
resource.empowered¦%s liberado: habilidade potencializada!¦%s libéré : capacité renforcée !¦%s freigesetzt: verstärkte Fähigkeit!
hud.shown¦HUD exibido¦ATH affiché¦HUD eingeblendet
hud.hidden¦HUD oculto (pressione O para exibir)¦ATH masqué (appuyez sur O pour l'afficher)¦HUD ausgeblendet (O zum Einblenden)
""")

add('aptitudes.unique.', """
granted¦✦ %s obteve a habilidade única %s. Ninguém mais pode tê-la!¦✦ %s a obtenu la capacité unique %s. Personne d'autre ne peut la posséder !¦✦ %s hat die einzigartige Fähigkeit %s erhalten. Niemand sonst kann sie besitzen!
taken¦Você concluiu o feito de %s, mas a habilidade já pertence a %s.¦Vous avez accompli l'exploit pour %s, mais la capacité appartient déjà à %s.¦Du hast die Leistung für %s erbracht, aber die Fähigkeit gehört bereits %s.
already_own¦Você concluiu o feito de %s, mas já possui uma habilidade única.%s¦Vous avez accompli l'exploit pour %s, mais vous possédez déjà une capacité unique.%s¦Du hast die Leistung für %s erbracht, besitzt aber bereits eine einzigartige Fähigkeit.%s
released¦A habilidade única %s está disponível novamente (%s ficou inativo por tempo demais).¦La capacité unique %s est de nouveau disponible (%s est resté inactif trop longtemps).¦Die einzigartige Fähigkeit %s ist wieder frei (%s war zu lange inaktiv).
none¦Você não tem lendária: aprenda no fim da árvore da sua classe (nível 25).¦Vous n'avez pas de légendaire : apprenez-la au bout de l'arbre de votre rôle (niveau 25).¦Du hast keine legendäre Fähigkeit: Erlerne sie am Ende deines Rollenbaums (Stufe 25).
negated¦Você está em um Domínio de Negação!¦Vous êtes dans un Domaine de négation !¦Du befindest dich in einer Zone der Negation!
free¦Disponível¦Libre¦Frei
""")

add('aptitudes.souls.', """
rested¦Você descansa na Fogueira. Vida e mana restaurados; renascimento definido.¦Vous vous reposez au feu de camp. Santé et mana restaurés ; réapparition définie.¦Du rastest am Leuchtfeuer. Leben und Mana wiederhergestellt; Wiederbelebungspunkt gesetzt.
need_bonfire¦Você deve estar ao lado da Fogueira onde descansou.¦Vous devez être près du feu de camp où vous vous êtes reposé.¦Du musst neben dem Leuchtfeuer stehen, an dem du gerastet hast.
not_enough¦Você precisa de %s níveis de XP (tem %s).¦Il vous faut %s niveaux d'XP (vous en avez %s).¦Du benötigst %s EP-Stufen (du hast %s).
leveled¦Nível de alma %s (−%s níveis de XP). A cada 3 níveis de alma = 1 ponto de atributo.¦Niveau d'âme %s (−%s niveaux d'XP). Tous les 3 niveaux d'âme = 1 point d'attribut.¦Seelenstufe %s (−%s EP-Stufen). Je 3 Seelenstufen = 1 Attributpunkt.
stain_left¦Sua XP (%s pontos) permanece onde você caiu: %s, %s, %s. Recupere antes de morrer novamente.¦Votre XP (%s points) reste là où vous êtes tombé : %s, %s, %s. Récupérez-la avant de mourir à nouveau.¦Deine EP (%s Punkte) bleiben am Todesort: %s, %s, %s. Hole sie vor dem nächsten Tod zurück.
stain_lost¦Você morreu antes de recuperar: %s pontos de XP perdidos.¦Vous êtes mort avant de la récupérer : %s points d'XP perdus.¦Du bist vor der Rückholung gestorben: %s EP-Punkte verloren.
recovered¦XP recuperada: +%s pontos¦XP récupérée : +%s points¦EP zurückgeholt: +%s Punkte
""")

add('ultimate.aptitudes.', """
berserker¦Ira Implacável¦Colère implacable¦Unaufhaltsamer Zorn
berserker.desc¦8 s sem poder morrer (a vida não cai abaixo de 1), com Força II, Velocidade II e Resistência.¦8 s sans pouvoir mourir (la santé ne descend jamais sous 1), avec Force II, Vitesse II et Résistance.¦8 s lang unsterblich (Leben fällt nie unter 1), mit Stärke II, Schnelligkeit II und Resistenz.
mage¦Singularidade¦Singularité¦Singularität
mage.desc¦Um buraco negro no ponto que você mira atrai e fere inimigos por 5 s. Causa 3 de dano por segundo.¦Un trou noir au point visé attire et blesse les ennemis pendant 5 s. Il inflige 3 dégâts par seconde.¦Ein schwarzes Loch am Zielpunkt zieht Feinde 5 s lang an und verletzt sie. Es verursacht 3 Schaden pro Sekunde.
assassin¦Execução Sombria¦Exécution des ombres¦Schattenhinrichtung
assassin.desc¦Salta atrás de até 5 inimigos próximos; os com menos de 30% de vida morrem na hora e os demais recebem 11 de dano.¦Vous bondissez derrière jusqu'à 5 ennemis proches ; ceux sous 30% de santé meurent sur-le-champ, les autres subissent 11 dégâts.¦Du springst hinter bis zu 5 nahe Feinde; Ziele unter 30% Leben sterben sofort, die übrigen erleiden 11 Schaden.
herbalist¦Jardim do Éden¦Jardin d'Éden¦Garten Eden
herbalist.desc¦Área de 8 blocos por 10 s: aliados regeneram e são purificados; inimigos são envenenados.¦Zone de 8 blocs pendant 10 s : les alliés régénèrent et sont purifiés ; les ennemis sont empoisonnés.¦Bereich von 8 Blöcken für 10 s: Verbündete regenerieren und werden gereinigt; Feinde werden vergiftet.
engineer¦Ataque Orbital¦Frappe orbitale¦Orbitalschlag
engineer.desc¦12 impactos em 3 s ao redor do ponto que você mira. Não quebram blocos e só ferem e empurram inimigos. 14.5 de dano por impacto.¦12 impacts en 3 s autour du point visé. Ils ne détruisent pas les blocs et ne blessent et repoussent que les ennemis. 14.5 dégâts par impact.¦12 Einschläge in 3 s um den anvisierten Punkt. Sie zerstören keine Blöcke und verletzen und stoßen nur Feinde zurück. 14.5 Schaden pro Einschlag.
lancer¦Lança Celestial¦Lance céleste¦Himmlische Lanze
lancer.desc¦Salto enorme e mergulho com uma onda de choque devastadora: 15.5 de dano em inimigos a 6 blocos.¦Bond immense puis plongeon avec une onde de choc dévastatrice : 15.5 dégâts aux ennemis dans un rayon de 6 blocs.¦Gewaltiger Sprung und Sturzangriff mit verheerender Schockwelle: 15.5 Schaden an Feinden im Umkreis von 6 Blöcken.
swordsman¦Mil Cortes¦Mille entailles¦Tausend Schnitte
swordsman.desc¦15 cortes em 3 s no inimigo mais próximo, ignorando a invulnerabilidade entre golpes. 4 de dano por corte.¦15 coups en 3 s sur l'ennemi le plus proche, ignorant l'invulnérabilité entre les coups. 4 dégâts par coup.¦15 Hiebe in 3 s gegen den nächsten Feind, die die Unverwundbarkeit zwischen den Treffern ignorieren. 4 Schaden pro Hieb.
paladin¦Reino Eterno¦Royaume éternel¦Ewiges Königreich
paladin.desc¦Área de 8 blocos por 8 s: aliados não podem morrer e mortos-vivos queimam.¦Zone de 8 blocs pendant 8 s : les alliés ne peuvent pas mourir et les morts-vivants brûlent.¦Bereich von 8 Blöcken für 8 s: Verbündete können nicht sterben und Untote brennen.
necromancer¦Maré Carmesim¦Marée carmin¦Purpurflut
necromancer.desc¦Drena inimigos em 10 blocos, cura você, completa seu exército de servos e o enfurece.¦Draine les ennemis dans un rayon de 10 blocs, vous soigne, complète votre armée de serviteurs et la déchaîne.¦Entzieht Feinden im Umkreis von 10 Blöcken Leben, heilt dich, füllt deine Dienerarmee auf und versetzt sie in Raserei.
druid¦Fúria da Natureza¦Fureur de la nature¦Zorn der Natur
druid.desc¦Invoca 3 lobos espirituais aliados (30 s) e enraíza inimigos próximos.¦Invoque 3 loups spirituels alliés (30 s) et enracine les ennemis proches.¦Beschwört 3 verbündete Geisterwölfe (30 s) und verwurzelt nahe Feinde.
merchant¦Cassino da Fortuna¦Casino de la fortune¦Glückskasino
merchant.desc¦Roleta: prêmio máximo, poder, cura completa, chuva de ouro, maldição nos inimigos… ou a casa vence.¦Roulette : gros lot, puissance, soin complet, pluie d'or, malédiction des ennemis… ou la maison gagne.¦Roulette: Jackpot, Macht, volle Heilung, Goldregen, Fluch auf Feinde… oder die Bank gewinnt.
monk¦Nirvana¦Nirvana¦Nirwana
monk.desc¦10 s intocável por criaturas, com Velocidade III, Força II e Supersalto.¦10 s intouchable par les créatures, avec Vitesse III, Force II et Sauts améliorés.¦10 s lang unantastbar für Kreaturen, mit Schnelligkeit III, Stärke II und Sprungkraft.
elementalist¦Convergência Elemental¦Convergence élémentaire¦Elementare Konvergenz
elementalist.desc¦Libera todos os seus elementos de uma vez. Com os elementos dela no nível 2 ou mais, seu elemento ativo a transforma em uma suprema: Desintegração (Terra, Fogo, Vento), Dilúvio celeste (Água, Relâmpago, Vento) ou Dualidade (Luz, Sombra).¦Libère tous vos éléments à la fois. Si ses éléments sont au niveau 2 ou plus, votre élément actif la change en suprême : Désintégration (Terre, Feu, Vent), Déluge céleste (Eau, Foudre, Vent) ou Dualité (Lumière, Ombre).¦Entfesselt alle deine Elemente zugleich. Sind ihre Elemente auf Stufe 2 oder höher, macht dein aktives Element daraus eine höchste Fähigkeit: Desintegration (Erde, Feuer, Wind), Himmelsflut (Wasser, Blitz, Wind) oder Dualität (Licht, Schatten).
shapeshifter¦Forma Primordial¦Forme primordiale¦Urgestalt
shapeshifter.desc¦Torna-se um Defensor por 20 s: +20 de vida, Força II, Resistência II, Escuridão em jogadores próximos e Estrondo Sônico como poder.¦Devient un Warden pendant 20 s : +20 de santé, Force II, Résistance II, Ténèbres aux joueurs proches et Bang sonique comme pouvoir.¦Werde für 20 s zum Warden: +20 Leben, Stärke II, Resistenz II, Dunkelheit für nahe Spieler und Schallknall als Kraft.
gunslinger¦Duelo ao Meio-Dia¦Duel à midi¦Zwölf Uhr mittags
gunslinger.desc¦Marca todos os inimigos em 32 blocos e, após 1 s, atira em todos ao mesmo tempo: 27 de dano cada.¦Marque tous les ennemis dans un rayon de 32 blocs et, après 1 s, leur tire dessus en même temps : 27 dégâts chacun.¦Markiert alle Feinde im Umkreis von 32 Blöcken und schießt nach 1 s gleichzeitig auf alle: je 27 Schaden.
weapon_summoner¦Arsenal Infinito¦Arsenal infini¦Unendliches Arsenal
weapon_summoner.desc¦Por 5 s, a cada meio segundo uma lâmina atinge cada inimigo em 16 blocos: 8 de dano por golpe.¦Pendant 5 s, toutes les demi-secondes, une lame frappe chaque ennemi dans un rayon de 16 blocs : 8 dégâts par coup.¦5 s lang trifft jede halbe Sekunde eine Klinge jeden Feind im Umkreis von 16 Blöcken: 8 Schaden pro Treffer.
hunter¦Caçada Selvagem¦Chasse sauvage¦Wilde Jagd
hunter.desc¦Marca todos os inimigos em 24 blocos (+35%% do seu dano) e os atinge com 3 salvas de flechas: 8 de dano por salva.¦Marque tous les ennemis dans un rayon de 24 blocs (+35%% de vos dégâts) et les frappe de 3 volées de flèches : 8 dégâts par volée.¦Markiert alle Feinde im Umkreis von 24 Blöcken (+35%% deines Schadens) und trifft sie mit 3 Pfeilsalven: 8 Schaden pro Salve.
bard¦Hino dos Heróis¦Hymne des héros¦Heldenhymne
bard.desc¦Aliados em 20 blocos: vida completa, Força II, Resistência II e Absorção IV por 15 s.¦Alliés dans un rayon de 20 blocs : santé complète, Force II, Résistance II et Absorption IV pendant 15 s.¦Verbündete im Umkreis von 20 Blöcken: volles Leben, Stärke II, Resistenz II und Absorption IV für 15 s.
warlock¦Avatar Demoníaco¦Avatar démoniaque¦Dämonischer Avatar
warlock.desc¦15 s: Força II, Resistência, imunidade ao fogo, Velocidade e 20%% de roubo de vida.¦15 s : Force II, Résistance, immunité au feu, Vitesse et 20%% de vol de vie.¦15 s: Stärke II, Resistenz, Feuerimmunität, Schnelligkeit und 20%% Lebensraub.
tamer¦Rei das Feras¦Roi des bêtes¦König der Bestien
tamer.desc¦Invoca um golem de ferro e 3 lobos aliados por 30 s.¦Invoque un golem de fer et 3 loups alliés pendant 30 s.¦Beschwört einen Eisengolem und 3 verbündete Wölfe für 30 s.
""")

add('supreme.aptitudes.', """
disintegration¦Desintegração¦Désintégration¦Desintegration
celestial_flood¦Dilúvio celeste¦Déluge céleste¦Himmelsflut
duality¦Dualidade¦Dualité¦Dualität
""")
add('signature.aptitudes.', """
berserker¦Rugido do Julgamento¦Rugissement du jugement¦Urteilsgebrüll
berserker.desc¦Criaturas em 8 blocos perdem METADE da vida atual; você ganha Força III e Velocidade II (15 s).¦Les créatures dans un rayon de 8 blocs perdent la MOITIÉ de leur santé actuelle ; vous gagnez Force III et Vitesse II (15 s).¦Kreaturen im Umkreis von 8 Blöcken verlieren die HÄLFTE ihres aktuellen Lebens; du erhältst Stärke III und Schnelligkeit II (15 s).
mage¦Chuva de Runas¦Pluie de runes¦Runenregen
mage.desc¦8 runas arcanas caem no ponto que você mira: dano mágico em área e recuo. Sem fogo nem explosões. Mestre / Definitivo: 9 / 10 de dano por runa.¦8 runes arcaniques tombent sur le point visé : dégâts magiques de zone et recul. Sans feu ni explosions. Maître / Ultime : 9 / 10 dégâts par rune.¦8 arkane Runen fallen auf den anvisierten Punkt: magischer Flächenschaden und Rückstoß. Kein Feuer, keine Explosionen. Meister / Ultimativ: 9 / 10 Schaden pro Rune.
assassin¦Marca da Morte¦Marque de mort¦Todesmal
assassin.desc¦Marca o alvo: ele recebe o TRIPLO de dano de você por 10 s.¦Marque la cible : elle subit le TRIPLE de vos dégâts pendant 10 s.¦Markiert das Ziel: Es erleidet 10 s lang DREIFACHEN Schaden von dir.
herbalist¦Elixir da Vida¦Élixir de vie¦Lebenselixier
herbalist.desc¦Purifica aliados próximos e concede Regeneração III e vida extra.¦Purifie les alliés proches et accorde Régénération III et de la santé supplémentaire.¦Reinigt nahe Verbündete und gewährt Regeneration III und zusätzliches Leben.
engineer¦Sinalizador Tático¦Balise tactique¦Taktisches Signal
engineer.desc¦1º uso: define um ponto de teleporte. 2º uso: retorna com blindagem (Absorção IV + Resistência II).¦1re utilisation : place un point de téléportation. 2e : y revient avec blindage (Absorption IV + Résistance II).¦1. Nutzung: Setzt einen Teleportpunkt. 2. Nutzung: Rückkehr mit Panzerung (Absorption IV + Resistenz II).
lancer¦Investida Imparável¦Charge irrésistible¦Unaufhaltsamer Ansturm
lancer.desc¦3 s de investidas contínuas que atropelam inimigos; intocável por criaturas durante o efeito.¦3 s de charges continues piétinant les ennemis ; intouchable par les créatures pendant ce temps.¦3 s lang ununterbrochene Anstürme, die Feinde niedertrampeln; währenddessen unantastbar für Kreaturen.
swordsman¦Corte Dimensional¦Entaille dimensionnelle¦Dimensionsschnitt
swordsman.desc¦Um corte de 14 blocos atravessa todos os inimigos: 20 de dano.¦Une entaille sur 14 blocs traverse tous les ennemis : 20 dégâts.¦Ein 14 Blöcke langer Hieb durch alle Feinde: 20 Schaden.
paladin¦Bastião Sagrado¦Bastion sacré¦Heilige Bastion
paladin.desc¦10 s sem receber NENHUM dano, +50 de mana, Vida Extra III, Absorção III, Resistência II e cura completa.¦10 s sans subir AUCUN dégât, +50 de mana, Bonus de santé III, Absorption III, Résistance II et soin complet.¦10 s lang KEIN Schaden, +50 Mana, Lebensenergie III, Absorption III, Resistenz II und volle Heilung.
necromancer¦Exército de Sangue¦Armée de sang¦Blutarmee
necromancer.desc¦Ergue 4 servos com Força II e Resistência II. Passiva (Mestre): seus servos são mais resistentes e o dano deles cura você.¦Relève 4 serviteurs avec Force II et Résistance II. Passif (Maître) : vos serviteurs sont plus robustes et leurs dégâts vous soignent.¦Erweckt 4 Diener mit Stärke II und Resistenz II. Passiv (Meister): Deine Diener sind widerstandsfähiger und ihr Schaden heilt dich.
druid¦Renovação da Floresta (passiva)¦Renouveau de la forêt (passif)¦Waldneubeginn (passiv)
druid.desc¦Ao morrer, você revive como com um Totem da Imortalidade. Uma vez a cada 5 minutos.¦À votre mort, vous ressuscitez comme avec un Totem d'immortalité. Une fois toutes les 5 minutes.¦Beim Tod wirst du wie durch ein Totem der Unsterblichkeit wiederbelebt. Einmal alle 5 Minuten.
merchant¦Senhor do Mercado (passiva)¦Seigneur du marché (passif)¦Marktherr (passiv)
merchant.desc¦Herói da Vila V permanente (descontos enormes) e Sorte.¦Héros du village V permanent (énormes remises) et Chance.¦Dauerhaft Held des Dorfes V (riesige Rabatte) und Glück.
monk¦Bênção do Mestre¦Bénédiction du maître¦Segen des Meisters
monk.desc¦Cura totalmente aliados em 10 blocos e concede Força II, Velocidade II, Resistência II e Regeneração II (20 s).¦Soigne entièrement les alliés dans un rayon de 10 blocs et accorde Force II, Vitesse II, Résistance II et Régénération II (20 s).¦Heilt Verbündete im Umkreis von 10 Blöcken vollständig und gewährt Stärke II, Schnelligkeit II, Resistenz II und Regeneration II (20 s).
elementalist¦Bastião Elemental¦Bastion élémentaire¦Elementarbastion
elementalist.desc¦Ergue uma parede do elemento principal e libera seu domínio por 10 s, ferindo todos os inimigos dentro.¦Érige un mur de votre élément principal et libère son domaine pendant 10 s, blessant tous les ennemis à l'intérieur.¦Errichtet eine Wand deines Hauptelements und entfesselt dessen Domäne für 10 s, die alle Feinde darin verletzt.
shapeshifter¦Caos de Formas¦Chaos des formes¦Gestaltenchaos
shapeshifter.desc¦Pegadinha: transforma jogadores próximos em galinhas por 10 s e faz monstros levitarem.¦Farce : transforme les joueurs proches en poules pendant 10 s et fait léviter les monstres.¦Streich: Verwandelt nahe Spieler für 10 s in Hühner und lässt Monster schweben.
gunslinger¦Rajada Infinita¦Barrage sans fin¦Endloses Sperrfeuer
gunslinger.desc¦20 disparos em 2 s contra inimigos próximos. Mestre / Definitivo: 5 / 5.5 de dano por disparo.¦20 tirs en 2 s sur les ennemis proches. Maître / Ultime : 5 / 5.5 dégâts par tir.¦20 Schüsse in 2 s auf nahe Feinde. Meister / Ultimativ: 5 / 5.5 Schaden pro Schuss.
weapon_summoner¦Mil Lâminas¦Mille lames¦Tausend Klingen
weapon_summoner.desc¦Um anel de lâminas em 5 blocos fere e empurra inimigos. Mestre / Definitivo: 18 / 20 de dano.¦Un cercle de lames sur 5 blocs blesse et repousse les ennemis. Maître / Ultime : 18 / 20 dégâts.¦Ein Klingenring im Umkreis von 5 Blöcken verletzt und stößt Feinde zurück. Meister / Ultimativ: 18 / 20 Schaden.
hunter¦Disparo do Caçador¦Tir du chasseur¦Jägerschuss
hunter.desc¦Um disparo que atravessa tudo em 40 blocos. Mestre / Definitivo: 20 / 22 de dano.¦Un tir qui transperce tout sur 40 blocs. Maître / Ultime : 20 / 22 dégâts.¦Ein Schuss, der alles auf 40 Blöcken durchdringt. Meister / Ultimativ: 20 / 22 Schaden.
bard¦Sinfonia de Guerra¦Symphonie de guerre¦Kriegssymphonie
bard.desc¦Aliados em 16 blocos: Força II, Velocidade II e Regeneração por 15 s.¦Alliés dans un rayon de 16 blocs : Force II, Vitesse II et Régénération pendant 15 s.¦Verbündete im Umkreis von 16 Blöcken: Stärke II, Schnelligkeit II und Regeneration für 15 s.
warlock¦Portal do Abismo¦Porte de l'abîme¦Abgrundtor
warlock.desc¦Abre um portal na direção do olhar: inimigos em 8 blocos sofrem Decomposição II e levitação. Mestre / Definitivo: 14 / 16 de dano.¦Ouvre une porte au point visé : les ennemis dans un rayon de 8 blocs subissent Wither II et lévitation. Maître / Ultime : 14 / 16 dégâts.¦Öffnet ein Tor am Zielpunkt: Feinde im Umkreis von 8 Blöcken erhalten Wither II und Levitation. Meister / Ultimativ: 14 / 16 Schaden.
tamer¦Matilha Espectral¦Meute spectrale¦Spektralrudel
tamer.desc¦Invoca 4 lobos aliados com Força II por 30 s.¦Invoque 4 loups alliés avec Force II pendant 30 s.¦Beschwört 4 verbündete Wölfe mit Stärke II für 30 s.
""")

add('unique.aptitudes.', """
adaptation¦Roda da Adaptação¦Roue d'adaptation¦Rad der Anpassung
adaptation.desc¦Passiva: cada golpe do mesmo tipo de dano aumenta sua resistência em 10% por 60 s (máx. 80%). Ativa: 10 s de imunidade ao último tipo de dano recebido e Regeneração II.¦Passif : chaque coup du même type de dégâts augmente votre résistance de 10% pendant 60 s (max 80%). Actif : 10 s d'immunité au dernier type de dégâts subi et Régénération II.¦Passiv: Jeder Treffer desselben Schadenstyps erhöht deine Resistenz dagegen für 60 s um 10% (max. 80%). Aktiv: 10 s Immunität gegen den zuletzt erlittenen Schadenstyp und Regeneration II.
adaptation.condition¦Receber dano de %s/%s tipos diferentes¦Subir %s/%s types de dégâts différents¦Schaden durch %s/%s verschiedene Typen erleiden
greed¦Coroa da Ganância¦Couronne d'avidité¦Krone der Gier
greed.desc¦Passiva: 15% de esmeralda extra ao abater. Ativa: rouba todos os efeitos benéficos de quem estiver em 8 blocos.¦Passif : 15% d'émeraude supplémentaire à l'élimination. Actif : vole tous les effets bénéfiques de quiconque dans un rayon de 8 blocs.¦Passiv: 15% Chance auf einen zusätzlichen Smaragd bei Tötungen. Aktiv: Stiehlt alle positiven Effekte von allen im Umkreis von 8 Blöcken.
greed.condition¦Carregar %s/%s blocos de esmeralda¦Porter %s/%s blocs d'émeraude¦%s/%s Smaragdblöcke tragen
void_archive¦Arquivo do Vazio¦Archives du vide¦Archiv der Leere
void_archive.desc¦Passiva: memoriza a última habilidade de classe usada por qualquer jogador em 16 blocos. Ativa: você a lança no grau 3.¦Passif : mémorise la dernière capacité de rôle utilisée par un joueur dans un rayon de 16 blocs. Actif : vous la lancez au rang 3.¦Passiv: Merkt sich die letzte Rollenfähigkeit eines Spielers im Umkreis von 16 Blöcken. Aktiv: Du wirkst sie selbst auf Rang 3.
void_archive.condition¦Classes no nível 10+: %s/%s¦Rôles au niveau 10+ : %s/%s¦Rollen auf Stufe 10+: %s/%s
fungal¦Praga Fúngica¦Peste fongique¦Pilzplage
fungal.desc¦Passiva: seus golpes infectam (veneno), espalhando-se na morte. Ativa: nuvem de esporos por 6 s (Veneno II, Cegueira).¦Passif : vos coups infectent (poison), qui se propage à la mort. Actif : nuage de spores pendant 6 s (Poison II, Cécité).¦Passiv: Deine Treffer infizieren (Gift), das sich beim Tod ausbreitet. Aktiv: 6 s Sporenwolke (Gift II, Blindheit).
fungal.condition¦Abates sobre micélio: %s/%s¦Éliminations sur mycélium : %s/%s¦Tötungen auf Myzel: %s/%s
parasite¦Parasita¦Parasite¦Parasit
parasite.desc¦Passiva: 10% de roubo de vida. Ativa: prende-se a um alvo, drenando 2 de vida por segundo por 5 s enquanto fica invisível.¦Passif : 10% de vol de vie. Actif : s'accroche à une cible, drainant 2 points de santé par seconde pendant 5 s en restant invisible.¦Passiv: 10% Lebensraub. Aktiv: Hefte dich unsichtbar an ein Ziel und entziehe ihm 5 s lang 2 Leben pro Sekunde.
parasite.condition¦Abates com 3 corações ou menos: %s/%s¦Éliminations avec 3 cœurs ou moins : %s/%s¦Tötungen mit höchstens 3 Herzen: %s/%s
hellfire¦Fogo Infernal¦Feu infernal¦Höllenfeuer
hellfire.desc¦Passiva: imunidade ao fogo; seus golpes queimam. Ativa: nova infernal (10 de dano em área e fogo no chão).¦Passif : immunité au feu ; vos coups brûlent. Actif : nova infernale (10 dégâts de zone et feu au sol).¦Passiv: Feuerimmunität; deine Treffer entzünden. Aktiv: Höllennova (10 Flächenschaden und Feuer am Boden).
hellfire.condition¦Segundos na lava: %s/%s¦Secondes dans la lave : %s/%s¦Sekunden in Lava: %s/%s
chosen_king¦Rei Escolhido¦Roi élu¦Auserwählter König
chosen_king.desc¦Passiva: +4 corações; Força e Regeneração para aliados em 12 blocos. Ativa: Decreto Real (inimigos em 16 blocos ficam quase imóveis e enfraquecidos).¦Passif : +4 cœurs ; Force et Régénération aux alliés dans un rayon de 12 blocs. Actif : Décret royal (ennemis dans un rayon de 16 blocs presque immobilisés et affaiblis).¦Passiv: +4 Herzen; Stärke und Regeneration für Verbündete im Umkreis von 12 Blöcken. Aktiv: Königliches Dekret (Feinde im Umkreis von 16 Blöcken fast bewegungslos und geschwächt).
chosen_king.condition¦Derrotar o Wither e o Dragão: %s/%s¦Vaincre le Wither et le Dragon : %s/%s¦Wither und Drache besiegen: %s/%s
spacetime¦Senhor do Espaço-Tempo¦Seigneur de l'espace-temps¦Herr der Raumzeit
spacetime.desc¦Passiva: posição e vida registradas a cada segundo. Ativa: retrocede 5 segundos (posição e vida).¦Passif : votre position et votre santé sont enregistrées chaque seconde. Actif : remonte de 5 secondes (position et santé).¦Passiv: Position und Leben werden jede Sekunde gespeichert. Aktiv: 5 Sekunden zurückspulen (Position und Leben).
spacetime.condition¦Pérolas do Ender usadas: %s/%s¦Perles de l'Ender utilisées : %s/%s¦Benutzte Enderperlen: %s/%s
negation¦Domínio de Negação¦Domaine de négation¦Zone der Negation
negation.desc¦Passiva: imunidade a efeitos negativos. Ativa: área de 8 s onde outros jogadores NÃO podem usar habilidades e criaturas perdem seus efeitos.¦Passif : immunité aux effets négatifs. Actif : zone de 8 s où les autres joueurs NE PEUVENT PAS utiliser de capacités et les créatures perdent leurs effets.¦Passiv: immun gegen negative Effekte. Aktiv: 8 s Zone, in der andere Spieler KEINE Fähigkeiten nutzen können und Kreaturen ihre Effekte verlieren.
negation.condition¦Baldes de leite bebidos: %s/%s¦Seaux de lait bus : %s/%s¦Getrunkene Milcheimer: %s/%s
geneticist¦Transmutador Natural¦Alchimiste du vivant¦Naturwandler
geneticist.desc¦Passiva: filhotes próximos crescem 10× mais rápido. Ativa: transforma animais próximos em outras espécies.¦Passif : les jeunes animaux proches grandissent 10× plus vite. Actif : transforme les animaux proches en d'autres espèces.¦Passiv: Nahe Jungtiere wachsen 10× schneller. Aktiv: Verwandelt nahe Tiere in andere Arten.
geneticist.condition¦Animais reproduzidos: %s/%s¦Animaux reproduits : %s/%s¦Gezüchtete Tiere: %s/%s
mirror¦Espelho Perfeito¦Miroir parfait¦Perfekter Spiegel
mirror.desc¦Ativa: copia a criatura que você olha (qualquer criatura): transforma-se nela por 30 s e ganha metade da vida máxima dela.¦Actif : copie la créature regardée (n'importe laquelle) : prenez sa forme pendant 30 s et gagnez la moitié de sa santé maximale.¦Aktiv: Kopiere die anvisierte Kreatur (jede beliebige): Werde für 30 s zu ihr und erhalte die Hälfte ihres maximalen Lebens.
mirror.condition¦Formas desbloqueadas: %s/%s¦Formes débloquées : %s/%s¦Freigeschaltete Formen: %s/%s
exploiter¦Explorador de Recursos¦Exploiteur¦Ausbeuter
exploiter.desc¦Passiva: 25% de minério duplo. Ativa: 15 s de saque dobrado das criaturas abatidas e Sorte III.¦Passif : 25% de minerais doublés. Actif : 15 s de butin doublé sur vos éliminations et Chance III.¦Passiv: 25% doppelte Erze. Aktiv: 15 s doppelte Beute von getöteten Kreaturen und Glück III.
exploiter.condition¦Nível de Mineração: %s/%s¦Niveau de Minage : %s/%s¦Bergbaustufe: %s/%s
pendragon¦Pendragon¦Pendragon¦Pendragon
pendragon.desc¦Passiva: com espada, +4 de armadura e +10% de dano. Ativa: Excalibur, um raio de luz de 30 blocos (16 de dano, dobro contra mortos-vivos).¦Passif : avec une épée, +4 d'armure et +10% de dégâts. Actif : Excalibur, rayon de lumière de 30 blocs (16 dégâts, doublés contre les morts-vivants).¦Passiv: Mit einem Schwert +4 Rüstung und +10% Schaden. Aktiv: Excalibur, ein 30 Blöcke langer Lichtstrahl (16 Schaden, doppelt gegen Untote).
pendragon.condition¦Espadachim ou Paladino Definitivo: %s/%s¦Épéiste ou Paladin Ultime : %s/%s¦Ultimativer Schwertkämpfer oder Paladin: %s/%s
sky_lord¦Senhor dos Céus¦Seigneur des cieux¦Herr der Lüfte
sky_lord.desc¦Passiva: imunidade a dano de queda. Ativa: 12 s de voo livre.¦Passif : immunité aux dégâts de chute. Actif : 12 s de vol libre.¦Passiv: immun gegen Fallschaden. Aktiv: 12 s freier Flug.
sky_lord.condition¦Quilômetros voados com élitros: %s/%s¦Kilomètres parcourus en élytres : %s/%s¦Mit Elytren geflogene Kilometer: %s/%s
stillness¦Quietude Eterna¦Quiétude éternelle¦Ewige Stille
stillness.desc¦Passiva: Resistência ao ficar agachado e imóvel. Ativa: para o tempo por 5 s em 12 blocos (criaturas e projéteis congelados).¦Passif : Résistance en restant accroupi immobile. Actif : arrête le temps pendant 5 s dans un rayon de 12 blocs (créatures et projectiles figés).¦Passiv: Resistenz beim reglosen Schleichen. Aktiv: Hält die Zeit für 5 s im Umkreis von 12 Blöcken an (Kreaturen und Projektile eingefroren).
stillness.condition¦Minutos agachado: %s/%s¦Minutes accroupi : %s/%s¦Geschlichene Minuten: %s/%s
harbinger¦Arauto da Morte¦Héraut de la mort¦Todesbote
harbinger.desc¦Passiva: mortos-vivos não atacam você. Ativa: sentencia um alvo; após 3 s ele perde 50% da vida máxima (10% para chefes).¦Passif : les morts-vivants ne vous attaquent pas. Actif : condamne une cible ; après 3 s, elle perd 50% de sa santé maximale (10% pour les boss).¦Passiv: Untote greifen dich nicht an. Aktiv: Verurteile ein Ziel; nach 3 s verliert es 50% seines maximalen Lebens (10% bei Bossen).
harbinger.condition¦Suas mortes: %s/%s¦Vos morts : %s/%s¦Eigene Tode: %s/%s
skypiercer¦Perfurador dos Céus¦Perce-ciel¦Himmelsdurchbohrer
skypiercer.desc¦Passiva: +1 de alcance. Ativa: uma lança celestial cai onde você olha: 14 de dano em 4 blocos, lançando inimigos.¦Passif : +1 d'allonge. Actif : une lance céleste tombe au point visé : 14 dégâts dans un rayon de 4 blocs, projetant les ennemis.¦Passiv: +1 Reichweite. Aktiv: Eine himmlische Lanze fällt auf dein Blickziel: 14 Schaden im Umkreis von 4 Blöcken und schleudert Feinde hoch.
skypiercer.condition¦¦¦
world_tree¦Árvore do Mundo¦Arbre-monde¦Weltenbaum
world_tree.desc¦Passiva: Regeneração sobre terra, grama ou folhas. Ativa: bosque sagrado por 8 s (8 blocos): jogadores curam 2/s e inimigos quase se enraízam.¦Passif : Régénération sur terre, herbe ou feuilles. Actif : bosquet sacré pendant 8 s (8 blocs) : les joueurs récupèrent 2/s et les ennemis sont presque immobilisés.¦Passiv: Regeneration auf Erde, Gras oder Laub. Aktiv: Heiliger Hain für 8 s (8 Blöcke): Spieler heilen 2/s und Feinde sind fast verwurzelt.
world_tree.condition¦¦¦
last_bullet¦A Última Bala¦La dernière balle¦Die letzte Kugel
last_bullet.desc¦Passiva: +10%% de dano à distância. Ativa: disparo de 40 blocos: 30 de dano (60 se o alvo estiver abaixo de metade da vida).¦Passif : +10%% de dégâts à distance. Actif : tir de 40 blocs : 30 dégâts (60 si la cible est sous la moitié de sa santé).¦Passiv: +10%% Fernkampfschaden. Aktiv: Ein Schuss über 40 Blöcke: 30 Schaden (60 bei weniger als halbem Leben des Ziels).
last_bullet.condition¦¦¦
gate_of_arms¦Portal de Armas¦Porte des armes¦Waffentor
gate_of_arms.desc¦Passiva: +1 lâmina flutuante máxima. Ativa: 30 espadas caem em 10 blocos ao seu redor por 3 s (4 de dano cada).¦Passif : +1 lame flottante maximale. Actif : 30 épées pleuvent dans un rayon de 10 blocs pendant 3 s (4 dégâts chacune).¦Passiv: +1 maximale schwebende Klinge. Aktiv: Ein 3 s langer Schwertregen mit 30 Schwertern im Umkreis von 10 Blöcken (je 4 Schaden).
gate_of_arms.condition¦¦¦
""")

add('path_effect.aptitudes.', """
lifesteal¦Roubo de vida¦Vol de vie¦Lebensraub
crit¦Acerto crítico (×1.5)¦Coup critique (×1.5)¦Kritischer Treffer (×1.5)
execute¦Execução (+dano contra inimigos abaixo de 35% de vida)¦Exécution (+dégâts contre les ennemis sous 35% de santé)¦Hinrichtung (+Schaden gegen Feinde unter 35% Leben)
thorns¦Espinhos (reflete dano corpo a corpo)¦Épines (renvoie les dégâts de mêlée)¦Dornen (wirft Nahkampfschaden zurück)
damage_reduction¦Redução de dano¦Réduction des dégâts¦Schadensverringerung
dodge¦Esquiva¦Esquive¦Ausweichen
mana_regen¦Regeneração de mana (por segundo)¦Régénération de mana (par seconde)¦Manaregeneration (pro Sekunde)
resource_gain¦Ganho de recurso de classe¦Gain de ressource de rôle¦Rollenressourcengewinn
regen¦Regeneração de vida (a cada 3 s)¦Régénération de santé (toutes les 3 s)¦Lebensregeneration (alle 3 s)
on_hit_poison¦Chance de envenenar¦Chance d'empoisonner¦Vergiftungschance
on_hit_slow¦Chance de desacelerar¦Chance de ralentir¦Verlangsamungschance
on_hit_fire¦Chance de queimar¦Chance de brûler¦Entzündungschance
on_hit_wither¦Chance de causar decomposição¦Chance d'infliger Wither¦Ausdörrungschance
minion_power¦Poder dos servos¦Puissance des serviteurs¦Dienerstärke
knockback¦Resistência a recuo¦Résistance au recul¦Rückstoßresistenz
speed¦Velocidade¦Vitesse¦Geschwindigkeit
max_health¦Vida máxima¦Santé maximale¦Maximales Leben
attack_speed¦Velocidade de ataque¦Vitesse d'attaque¦Angriffsgeschwindigkeit
luck¦Sorte¦Chance¦Glück
""")

add('setbonus.aptitudes.', """
berserker¦Couraça Furiosa¦Cuirasse de fureur¦Zornharnisch
berserker.desc¦+10%% de dano; Força I abaixo de 50%% de vida¦+10%% de dégâts ; Force I sous 50%% de santé¦+10%% Schaden; Stärke I unter 50%% Leben
mage¦Vestes do Arquimago¦Robes d'archimage¦Erzmagierrobe
mage.desc¦−25%% de custo de mana; +15%% de dano mágico¦−25%% de coût en mana ; +15%% de dégâts magiques¦−25%% Manakosten; +15%% magischer Schaden
assassin¦Manto das Sombras¦Voile d'ombre¦Schattenhülle
assassin.desc¦+10%% de velocidade; +30%% de dano contra alvos que não atacam você¦+10%% de vitesse ; +30%% de dégâts aux cibles qui ne vous attaquent pas¦+10%% Geschwindigkeit; +30%% Schaden gegen Ziele, die dich nicht angreifen
herbalist¦Traje do Boticário¦Tenue d'apothicaire¦Apothekergewand
herbalist.desc¦Imunidade a veneno e fome; cura 1 de vida a cada 5 s¦Immunité au poison et à la faim ; soigne 1 PV toutes les 5 s¦Immun gegen Gift und Hunger; heilt alle 5 s 1 Leben
engineer¦Exoesqueleto de Cobre¦Exoarmure en cuivre¦Kupferexoskelett
engineer.desc¦−40%% de dano de explosões; −15%% de recarga¦−40%% de dégâts d'explosion ; −15%% de recharge¦−40%% Explosionsschaden; −15%% Abklingzeit
lancer¦Armadura do Dragoneiro¦Armure de dragon¦Dragonerrüstung
lancer.desc¦+0.75 de alcance; +20%% de dano ao correr ou cavalgar¦+0.75 d'allonge ; +20%% de dégâts en sprintant ou à cheval¦+0.75 Reichweite; +20%% Schaden beim Sprinten oder Reiten
swordsman¦Armadura do Duelista¦Armure du duelliste¦Duellantenrüstung
swordsman.desc¦+10%% de velocidade de ataque; +15%% de dano com espadas¦+10%% de vitesse d'attaque ; +15%% de dégâts à l'épée¦+10%% Angriffsgeschwindigkeit; +15%% Schwertschaden
paladin¦Placas Consagradas¦Plaques consacrées¦Geweihte Plattenrüstung
paladin.desc¦+4 de vida máxima; −30%% de dano de mortos-vivos e +25%% contra eles¦+4 de santé maximale ; −30%% de dégâts des morts-vivants et +25%% contre eux¦+4 maximales Leben; −30%% Schaden durch Untote und +25%% gegen sie
necromancer¦Manto do Ossuário¦Voile d'ossuaire¦Beinhaushülle
necromancer.desc¦10%% de roubo de vida; imunidade a Decomposição¦10%% de vol de vie ; immunité à Wither¦10%% Lebensraub; immun gegen Ausdörrung
druid¦Casca Anciã¦Écorce ancienne¦Uralte Borke
druid.desc¦Regeneração à luz do sol; imunidade a cactos e arbustos¦Régénération au soleil ; immunité aux cactus et buissons¦Regeneration im Sonnenlicht; immun gegen Kakteen und Büsche
merchant¦Traje da Guilda¦Tenue de guilde¦Gildengewand
merchant.desc¦+2 de sorte; Herói da Vila permanente¦+2 de chance ; Héros du village permanent¦+2 Glück; dauerhaft Held des Dorfes
monk¦Quimono do Punho Sereno¦Gi du poing serein¦Gi der stillen Faust
monk.desc¦+30%% de dano desarmado; Supersalto I¦+30%% de dégâts à mains nues ; Sauts améliorés I¦+30%% unbewaffneter Schaden; Sprungkraft I
elementalist¦Manto dos Quatro Ventos¦Manteau des quatre vents¦Mantel der vier Winde
elementalist.desc¦Resistência ao fogo; sem congelamento; +15%% de dano mágico¦Résistance au feu ; aucun gel ; +15%% de dégâts magiques¦Feuerresistenz; kein Erfrieren; +15%% magischer Schaden
shapeshifter¦Pele Mutável¦Peau changeante¦Wandelhaut
shapeshifter.desc¦−15%% de recarga; +10%% de velocidade; visão noturna¦−15%% de recharge ; +10%% de vitesse ; vision nocturne¦−15%% Abklingzeit; +10%% Geschwindigkeit; Nachtsicht
gunslinger¦Sobretudo do Pistoleiro¦Cache-poussière du pistolero¦Revolverheldenmantel
gunslinger.desc¦+10%% de velocidade; +15%% de dano à distância¦+10%% de vitesse ; +15%% de dégâts à distance¦+10%% Geschwindigkeit; +15%% Fernkampfschaden
weapon_summoner¦Placas do Arsenal¦Plaques de l'arsenal¦Arsenalplattenrüstung
weapon_summoner.desc¦+3 de armadura; +15%% de dano corpo a corpo¦+3 d'armure ; +15%% de dégâts de mêlée¦+3 Rüstung; +15%% Nahkampfschaden
hunter¦Traje do Rastreador¦Tenue du pisteur¦Fährtensucherkleidung
hunter.desc¦+10%% de velocidade; visão noturna¦+10%% de vitesse ; vision nocturne¦+10%% Geschwindigkeit; Nachtsicht
bard¦Traje do Trovador¦Tenue du troubadour¦Troubadourgewand
bard.desc¦+4 de vida máxima; sorte para aliados próximos¦+4 de santé maximale ; chance aux alliés proches¦+4 maximales Leben; Glück für nahe Verbündete
warlock¦Vestes Amaldiçoadas¦Vêtements maudits¦Verfluchte Gewänder
warlock.desc¦8%% de roubo de vida; imunidade a Decomposição¦8%% de vol de vie ; immunité à Wither¦8%% Lebensraub; immun gegen Ausdörrung
tamer¦Peles do Domador¦Fourrures du dompteur¦Tierbändigerfelle
tamer.desc¦+4 de vida máxima; seus animais ganham Resistência¦+4 de santé maximale ; vos animaux gagnent Résistance¦+4 maximales Leben; deine Tiere erhalten Resistenz
""")

add('milestone.aptitudes.', """
mining.10¦Olhos de Mineiro¦Yeux de mineur¦Bergmannsaugen
mining.10.desc¦Visão noturna abaixo de Y=40¦Vision nocturne sous Y=40¦Nachtsicht unter Y=40
mining.20¦Picareta Ágil¦Pioche agile¦Flinke Spitzhacke
mining.20.desc¦Pressa com picareta (Pressa II no 50)¦Célérité avec une pioche (Célérité II au 50)¦Eile mit Spitzhacke (Eile II auf 50)
mining.30¦Veio Rico¦Filon riche¦Reiche Ader
mining.30.desc¦10%% de minérios dobrados¦10%% de minerais doublés¦10%% doppelte Erze
mining.40¦Sentido de Minério¦Sens du minerai¦Erzgespür
mining.40.desc¦Com picareta, destaca minérios próximos a cada 3 s¦Avec une pioche, révèle les minerais proches toutes les 3 s¦Mit Spitzhacke: hebt alle 3 s nahe Erze hervor
mining.50¦Mestre Mineiro¦Maître mineur¦Meisterbergmann
mining.50.desc¦Pressa II com picareta¦Célérité II avec une pioche¦Eile II mit Spitzhacke
excavation.10¦Pá Veloz¦Pelle rapide¦Schnelle Schaufel
excavation.10.desc¦Pressa com pá¦Célérité avec une pelle¦Eile mit Schaufel
excavation.20¦Caçador de Tesouros¦Chasseur de trésors¦Schatzsucher
excavation.20.desc¦3%% de tesouro ao escavar¦3%% de trésor en creusant¦3%% Schatzchance beim Graben
excavation.30¦Pés de Toupeira¦Pattes de taupe¦Maulwurfsfüße
excavation.30.desc¦−50%% de dano de queda¦−50%% de dégâts de chute¦−50%% Fallschaden
excavation.40¦Escavador Perito¦Terrassier expert¦Erfahrener Gräber
excavation.40.desc¦Pressa II com pá¦Célérité II avec une pelle¦Eile II mit Schaufel
excavation.50¦Arqueólogo¦Archéologue¦Archäologe
excavation.50.desc¦6%% de tesouro, incluindo diamantes¦6%% de trésor, dont des diamants¦6%% Schatzchance, einschließlich Diamanten
woodcutting.10¦Machado Veloz¦Hache rapide¦Schnelle Axt
woodcutting.10.desc¦Pressa com machado¦Célérité avec une hache¦Eile mit Axt
woodcutting.20¦Coletor¦Cueilleur¦Sammler
woodcutting.20.desc¦10%% de maçã ou muda ao cortar troncos¦10%% de pomme ou pousse en coupant des bûches¦10%% Chance auf Apfel oder Setzling aus Stämmen
woodcutting.30¦Lenhador¦Bûcheron¦Holzfäller
woodcutting.30.desc¦Agache com machado: derruba a árvore (32 troncos)¦Accroupi avec une hache : abat l'arbre (32 bûches)¦Mit Axt schleichen: fällt den Baum (32 Stämme)
woodcutting.40¦Machado Perito¦Hache experte¦Meisteraxt
woodcutting.40.desc¦Pressa II com machado¦Célérité II avec une hache¦Eile II mit Axt
woodcutting.50¦Lenhador Lendário¦Bûcheron légendaire¦Legendärer Holzfäller
woodcutting.50.desc¦Derruba até 96 troncos¦Abat jusqu'à 96 bûches¦Fällt bis zu 96 Stämme
farming.10¦Bem Alimentado¦Bien nourri¦Gut genährt
farming.10.desc¦Saturação a cada minuto¦Saturation chaque minute¦Sättigung jede Minute
farming.20¦Replantio¦Replantation¦Nachpflanzen
farming.20.desc¦Plantações colhidas se replantam sozinhas¦Les cultures récoltées se replantent¦Geerntete Pflanzen werden nachgepflanzt
farming.30¦Mão Verde¦Main verte¦Grüner Daumen
farming.30.desc¦Plantações próximas crescem mais rápido¦Les cultures proches poussent plus vite¦Nahe Pflanzen wachsen schneller
farming.40¦Colheita Farta¦Récolte abondante¦Reiche Ernte
farming.40.desc¦10%% de colheita tripla¦10%% de récolte triple¦10%% dreifache Ernte
farming.50¦Afinidade da Terra¦Accord de la terre¦Erdverbundenheit
farming.50.desc¦Regeneração sobre terra arada¦Régénération sur terre labourée¦Regeneration auf Ackerboden
combat.10¦Golpe Firme¦Frappe ferme¦Fester Schlag
combat.10.desc¦+1 de dano¦+1 dégât¦+1 Schaden
combat.20¦Crítico Vital¦Critique vital¦Lebenskrit
combat.20.desc¦Críticos curam 1 coração¦Les critiques soignent 1 cœur¦Kritische Treffer heilen 1 Herz
combat.30¦Último Suspiro¦Dernier souffle¦Letzter Atemzug
combat.30.desc¦Força I com pouca vida¦Force I à faible santé¦Stärke I bei wenig Leben
combat.40¦Veterano¦Vétéran¦Veteran
combat.40.desc¦+2 de dano extra¦+2 dégâts supplémentaires¦+2 zusätzlicher Schaden
combat.50¦Frenesi¦Frénésie¦Raserei
combat.50.desc¦Abater monstros concede Velocidade e Regeneração¦Tuer des monstres accorde Vitesse et Régénération¦Monstertötungen gewähren Schnelligkeit und Regeneration
archery.10¦Olho de Falcão¦Œil de faucon¦Falkenauge
archery.10.desc¦Flechas aplicam Brilho¦Les flèches appliquent Surbrillance¦Pfeile verleihen Leuchten
archery.20¦Aljava Infinita¦Carquois sans fond¦Bodenloser Köcher
archery.20.desc¦25%% de chance de conservar a flecha¦25%% de chance de conserver la flèche¦25%% Chance, den Pfeil zu behalten
archery.30¦Força da Puxada¦Puissance de traction¦Zugkraft
archery.30.desc¦+30%% de velocidade de flechas¦+30%% de vitesse des flèches¦+30%% Pfeilgeschwindigkeit
archery.40¦Flecha Pesada¦Flèche lourde¦Schwerer Pfeil
archery.40.desc¦Flechas desaceleram¦Les flèches ralentissent¦Pfeile verlangsamen
archery.50¦Perfuração¦Perforation¦Durchschuss
archery.50.desc¦Flechas atravessam 2 inimigos¦Les flèches traversent 2 ennemis¦Pfeile durchdringen 2 Feinde
defense.10¦Pele à Prova de Fogo¦Peau ignifuge¦Feuerfeste Haut
defense.10.desc¦−20%% de dano de fogo¦−20%% de dégâts de feu¦−20%% Feuerschaden
defense.20¦Barreira¦Barrière¦Barriere
defense.20.desc¦Absorção a cada minuto¦Absorption chaque minute¦Absorption jede Minute
defense.30¦Espinhos¦Épines¦Dornen
defense.30.desc¦Reflete 10%% do dano corpo a corpo¦Renvoie 10%% des dégâts de mêlée¦Wirft 10%% des Nahkampfschadens zurück
defense.40¦Bastião¦Bastion¦Bastion
defense.40.desc¦Resistência I com pouca vida¦Résistance I à faible santé¦Resistenz I bei wenig Leben
defense.50¦Segunda Chance¦Seconde chance¦Zweite Chance
defense.50.desc¦Sobrevive a um golpe fatal (a cada 10 min)¦Survit à un coup fatal (toutes les 10 min)¦Überlebe einen tödlichen Treffer (alle 10 Min.)
agility.10¦Saltitante¦Rebondissant¦Sprunghaft
agility.10.desc¦Supersalto I permanente¦Sauts améliorés I permanents¦Dauerhaft Sprungkraft I
agility.20¦Pouso Suave¦Atterrissage en douceur¦Sanfte Landung
agility.20.desc¦−50%% de dano de queda¦−50%% de dégâts de chute¦−50%% Fallschaden
agility.30¦Velocista¦Sprinteur¦Sprinter
agility.30.desc¦Velocidade I ao correr¦Vitesse I en sprintant¦Schnelligkeit I beim Sprinten
agility.40¦Passo Seguro¦Pas assuré¦Sicherer Tritt
agility.40.desc¦Sobe blocos sem pular¦Monte les blocs sans sauter¦Steigt ohne Sprung auf Blöcke
agility.50¦Pena¦Plume¦Feder
agility.50.desc¦Imunidade a dano de queda¦Immunité aux dégâts de chute¦Immun gegen Fallschaden
fishing.10¦Paciência¦Patience¦Geduld
fishing.10.desc¦+2-4 XP vanilla por peixe¦+2-4 XP vanilla par poisson¦+2-4 Vanilla-EP pro Fisch
fishing.20¦Nadadeiras¦Nageoires¦Flossen
fishing.20.desc¦Graça do Golfinho ao nadar¦Grâce du dauphin en nageant¦Gunst des Delfins beim Schwimmen
fishing.30¦Tesouro Submerso¦Trésor englouti¦Versunkener Schatz
fishing.30.desc¦5%% de tesouro marinho por peixe¦5%% de trésor marin par poisson¦5%% Meeresschatz pro Fisch
fishing.40¦Afinidade do Mar¦Accord de la mer¦Meeresverbundenheit
fishing.40.desc¦Poder do Aqueduto na água¦Force de conduit dans l'eau¦Meereskraft im Wasser
fishing.50¦Senhor das Marés¦Seigneur des marées¦Herr der Gezeiten
fishing.50.desc¦10%% de tesouro, pode incluir um Coração do Mar¦10%% de trésor, peut contenir un Cœur de la mer¦10%% Schatzchance, kann ein Herz des Meeres enthalten
enchanting.10¦Economia de Lápis-Lazúli¦Économie de lapis¦Lapissparer
enchanting.10.desc¦25%% de chance de recuperar 1 lápis-lazúli ao encantar¦25%% de chance de récupérer 1 lapis en enchantant¦25%% Chance auf 1 Lapis zurück beim Verzaubern
enchanting.20¦Mente Arcana¦Esprit arcanique¦Arkaner Geist
enchanting.20.desc¦+10 de mana máximo¦+10 de mana maximal¦+10 maximales Mana
enchanting.30¦Saber Engarrafado¦Savoir en bouteille¦Wissen in Flaschen
enchanting.30.desc¦20%% de chance de 2 frascos de experiência ao encantar¦20%% de chance d'obtenir 2 fioles d'expérience en enchantant¦20%% Chance auf 2 Erfahrungsfläschchen beim Verzaubern
enchanting.40¦Fluxo Arcano¦Flux arcanique¦Arkaner Fluss
enchanting.40.desc¦−10%% de recarga de habilidades¦−10%% de recharge des capacités¦−10%% Fähigkeitsabklingzeit
enchanting.50¦Arquiencantador¦Archienchanteur¦Erzverzauberer
enchanting.50.desc¦Cada encantamento restitui 1 nível¦Chaque enchantement rembourse 1 niveau¦Jede Verzauberung erstattet 1 Stufe
""")

add('aptitudes.', """
milestone.unlocked¦✦ Marco de %s (nível %s): %s¦✦ Palier de %s (niveau %s) : %s¦✦ Meilenstein für %s (Stufe %s): %s
milestone.second_chance¦Segunda chance! Você sobreviveu a um golpe fatal¦Seconde chance ! Vous avez survécu à un coup fatal¦Zweite Chance! Du hast einen tödlichen Treffer überlebt
toast.level¦Nv. %s¦Niv. %s¦St. %s
set.activated¦✦ Armadura Ascendida: %s¦✦ Armure ascendée : %s¦✦ Aufgestiegene Rüstung: %s
mech.counter_ready¦Reflexos! Seu próximo golpe causa +50%%¦Réflexes ! Votre prochain coup inflige +50%%¦Reflexe! Dein nächster Treffer verursacht +50%%
mech.free_cast¦Cargas arcanas: feitiço grátis¦Charges arcaniques : sort gratuit¦Arkane Ladungen: kostenloser Zauber
mech.overdrive¦SOBRECARGA!¦SURRÉGIME !¦ÜBERLASTUNG!
mech.encore¦Bis! A canção é lançada sem recarga¦Encore ! Le chant se déclenche sans recharge¦Zugabe! Das Lied wird ohne Abklingzeit ausgelöst
mech.crescendo¦Crescendo! Um final para seus aliados¦Crescendo ! Un final pour vos alliés¦Crescendo! Ein Finale für deine Verbündeten
""")

add('mech.aptitudes.', """
overdrive_on¦Sobrecarga %ss¦Surrégime %ss¦Überlastung %ss
seconds¦%ss¦%ss¦%ss
day¦Dia: cura¦Jour : soin¦Tag: Heilung
night¦Noite: +dano¦Nuit : +dégâts¦Nacht: +Schaden
tiger¦Tigre¦Tigre¦Tiger
crane¦Garça¦Grue¦Kranich
neutral¦Sem postura¦Aucune posture¦Keine Haltung
reaction_on¦Reação %ss¦Réaction %ss¦Reaktion %ss
reaction_ready¦Troque de elemento¦Changez d'élément¦Element wechseln
reaction_wait¦Reação em %ss¦Réaction dans %ss¦Reaktion in %ss
""")

add('fusion.aptitudes.', """
magma¦Magma¦Magma¦Magma
magma.3¦Vulcão¦Volcan¦Vulkan
magma.desc¦Fogo + Terra: queima e deixa uma poça de lava que causa dano por 3 s.¦Feu + Terre : brûle et laisse une flaque de lave qui blesse pendant 3 s.¦Feuer + Erde: verbrennt und hinterlässt 3 s lang eine Lavapfütze, die Schaden verursacht.
caldera¦Caldeira¦Caldeira¦Caldera
caldera.desc¦Fogo + Água: uma nuvem de vapor cega e desacelera quem estiver dentro.¦Feu + Eau : un nuage de vapeur aveugle et ralentit ceux qui s'y trouvent.¦Feuer + Wasser: Eine Dampfwolke blendet und verlangsamt alle darin.
wildfire¦Incêndio¦Incendie¦Lauffeuer
wildfire.desc¦Fogo + Vento: incendeia o inimigo e se espalha para até 3 próximos.¦Feu + Vent : enflamme l'ennemi et se propage à 3 autres proches.¦Feuer + Wind: entzündet den Feind und springt auf bis zu 3 nahe über.
plasma¦Plasma¦Plasma¦Plasma
plasma.desc¦Fogo + Relâmpago: muito mais dano a um inimigo e um pouco menos aos outros.¦Feu + Foudre : bien plus de dégâts à un ennemi, un peu moins aux autres.¦Feuer + Blitz: viel mehr Schaden an einem Feind, etwas weniger an den übrigen.
ice¦Gelo¦Glace¦Eis
ice.desc¦Água + Vento: congela e desacelera muito por 3 s.¦Eau + Vent : gèle et ralentit fortement pendant 3 s.¦Wasser + Wind: gefriert und verlangsamt 3 s lang stark.
wood¦Madeira¦Bois¦Holz
wood.desc¦Água + Terra: prende com raízes por 2 s e cura você.¦Eau + Terre : immobilise avec des racines pendant 2 s et vous soigne.¦Wasser + Erde: fesselt 2 s lang mit Wurzeln und heilt dich.
discharge¦Descarga¦Décharge¦Entladung
discharge.desc¦Água + Relâmpago: salta para até 3 inimigos próximos; causa mais dano aos molhados.¦Eau + Foudre : rebondit sur 3 ennemis proches ; blesse davantage les ennemis mouillés.¦Wasser + Blitz: springt auf bis zu 3 nahe Feinde über; trifft nasse Feinde härter.
avalanche¦Avalanche¦Avalanche¦Lawine
avalanche.desc¦Vento + Terra: arrasta os inimigos para a frente e os desacelera por 2 s.¦Vent + Terre : emporte les ennemis vers l'avant et les ralentit pendant 2 s.¦Wind + Erde: reißt Feinde nach vorn und verlangsamt sie 2 s lang.
tempest¦Tempestade¦Tempête¦Unwetter
tempest.desc¦Vento + Relâmpago: raios caem na área por 3 s.¦Vent + Foudre : la foudre frappe la zone pendant 3 s.¦Wind + Blitz: Blitze schlagen 3 s lang im Gebiet ein.
magnet¦Ímã¦Aimant¦Magnet
magnet.desc¦Terra + Relâmpago: junta os inimigos próximos em um ponto.¦Terre + Foudre : rassemble les ennemis proches en un point.¦Erde + Blitz: zieht nahe Feinde an einem Punkt zusammen.
holy_flame¦Chama Sagrada¦Flamme sacrée¦Heilige Flamme
holy_flame.desc¦Luz + Fogo: queima por 5 s e causa o dobro de dano a mortos-vivos.¦Lumière + Feu : brûle pendant 5 s et double les dégâts aux morts-vivants.¦Licht + Feuer: brennt 5 s lang und verursacht doppelten Schaden an Untoten.
holy_water¦Água Benta¦Eau bénite¦Weihwasser
holy_water.desc¦Luz + Água: cura você e os aliados próximos e remove efeitos negativos.¦Lumière + Eau : vous soigne, vous et les alliés proches, et retire les effets négatifs.¦Licht + Wasser: heilt dich und nahe Verbündete und entfernt schädliche Effekte.
pit¦Fosso¦Fosse¦Grube
pit.desc¦Sombra + Terra: puxa os inimigos para o chão, até os que voam, e os desacelera por 4 s.¦Ombre + Terre : plaque les ennemis au sol, même ceux qui volent, et les ralentit pendant 4 s.¦Schatten + Erde: zieht Feinde zu Boden, auch fliegende, und verlangsamt sie 4 s lang.
whisper¦Sussurro¦Murmure¦Flüstern
whisper.desc¦Sombra + Vento: os inimigos fogem por 2 s e você fica invisível por 3 s. Chefes não fogem.¦Ombre + Vent : les ennemis fuient pendant 2 s et vous devenez invisible 3 s. Les boss ne fuient pas.¦Schatten + Wind: Feinde fliehen 2 s lang und du wirst 3 s unsichtbar. Bosse fliehen nicht.
""")

add('party.', """
error.cannot_invite¦Você não pode convidar esse jogador. Somente o líder pode convidar e o grupo deve ter espaço.¦Vous ne pouvez pas inviter ce joueur. Seul le chef peut inviter et le groupe doit avoir de la place.¦Du kannst diesen Spieler nicht einladen. Nur der Anführer kann einladen und die Gruppe muss Platz haben.
error.invite_expired¦Esse convite de grupo expirou.¦Cette invitation de groupe a expiré.¦Diese Gruppeneinladung ist abgelaufen.
error.party_full¦O grupo não tem mais espaço ou você já está em um grupo.¦Le groupe est complet ou vous êtes déjà dans un groupe.¦Die Gruppe ist voll oder du bist bereits in einer Gruppe.
error.no_invite¦Você não tem convite de grupo pendente.¦Vous n'avez aucune invitation de groupe en attente.¦Du hast keine offene Gruppeneinladung.
error.not_member¦Você não está em um grupo.¦Vous n'êtes pas dans un groupe.¦Du bist in keiner Gruppe.
error.cannot_kick¦Somente o líder pode remover outro membro do grupo.¦Seul le chef peut retirer un autre membre du groupe.¦Nur der Anführer kann andere Gruppenmitglieder entfernen.
error.leader_only¦Somente o líder do grupo pode alterar este ajuste.¦Seul le chef du groupe peut modifier ce réglage.¦Nur der Gruppenanführer kann diese Einstellung ändern.
invite.accept¦[Aceitar]¦[Accepter]¦[Annehmen]
invite.reject¦[Recusar]¦[Refuser]¦[Ablehnen]
invite.message¦%s convidou você para um grupo. %s %s¦%s vous invite dans un groupe. %s %s¦%s hat dich in eine Gruppe eingeladen. %s %s
invite.sent¦Convite de grupo enviado a %s.¦Invitation de groupe envoyée à %s.¦Gruppeneinladung an %s gesendet.
invite.rejected¦Convite de grupo recusado.¦Invitation de groupe refusée.¦Gruppeneinladung abgelehnt.
invite.rejected_by¦%s recusou o convite de grupo.¦%s a refusé l'invitation de groupe.¦%s hat die Gruppeneinladung abgelehnt.
joined.other¦%s entrou no grupo.¦%s a rejoint le groupe.¦%s ist der Gruppe beigetreten.
joined.self¦Você entrou no grupo.¦Vous avez rejoint le groupe.¦Du bist der Gruppe beigetreten.
disbanded¦O grupo foi desfeito pelo líder.¦Le groupe a été dissous par son chef.¦Der Anführer hat die Gruppe aufgelöst.
left.other¦%s saiu do grupo.¦%s a quitté le groupe.¦%s hat die Gruppe verlassen.
left.self¦Você saiu do grupo.¦Vous avez quitté le groupe.¦Du hast die Gruppe verlassen.
kicked.self¦O líder removeu você do grupo.¦Le chef vous a retiré du groupe.¦Der Anführer hat dich aus der Gruppe entfernt.
kicked.other¦%s removido do grupo.¦%s a été retiré du groupe.¦%s aus der Gruppe entfernt.
pvp.enabled¦Fogo amigo ativado.¦Tir allié activé.¦Freundbeschuss aktiviert.
pvp.disabled¦Fogo amigo desativado.¦Tir allié désactivé.¦Freundbeschuss deaktiviert.
share.changed¦XP compartilhada definida como %s%%.¦Partage d'XP défini à %s%%.¦Geteilte EP auf %s%% gesetzt.
list.none¦Você não está em um grupo.¦Vous n'êtes pas dans un groupe.¦Du bist in keiner Gruppe.
list.header¦Grupo · XP compartilhada %s%% · %s¦Groupe · XP partagée %s%% · %s¦Gruppe · geteilte EP %s%% · %s
gui.title¦Grupo¦Groupe¦Gruppe
gui.pvp¦Fogo amigo¦Tir allié¦Freundbeschuss
gui.leave¦Sair¦Quitter¦Verlassen
gui.invite¦Convidar¦Inviter¦Einladen
gui.loading¦Carregando dados do grupo…¦Chargement des données du groupe…¦Gruppendaten werden geladen…
gui.share¦XP compartilhada: %s%%¦XP partagée : %s%%¦Geteilte EP: %s%%
gui.pvp_enabled¦Fogo amigo: ativado¦Tir allié : activé¦Freundbeschuss: an
gui.pvp_disabled¦Fogo amigo: desativado¦Tir allié : désactivé¦Freundbeschuss: aus
gui.members¦Membros¦Membres¦Mitglieder
gui.players¦Jogadores conectados¦Joueurs connectés¦Verbundene Spieler
gui.scroll¦Rolar · %s / %s¦Défilement · %s / %s¦Scrollen · %s / %s
gui.none¦Você ainda não está em um grupo. Convide um jogador conectado para criar um.¦Vous n'êtes pas encore dans un groupe. Invitez un joueur connecté pour en créer un.¦Noch in keiner Gruppe. Lade einen verbundenen Spieler ein, um eine zu gründen.
hud.other_dimension¦Outra dimensão¦Autre dimension¦Andere Dimension
hud.offline¦Desconectado¦Déconnecté¦Offline
""")

add('contract.aptitudes.', """
loading¦Carregando contratos…¦Chargement des contrats…¦Aufträge werden geladen…
header¦Grau: %s · Reputação %s · Ativos %s/%s¦Rang : %s · Réputation %s · Actifs %s/%s¦Rang: %s · Ruf %s · Aktiv %s/%s
offers¦Ofertas de hoje¦Offres du jour¦Heutige Angebote
active¦Em andamento¦En cours¦In Arbeit
none¦Você não tem contratos em andamento.¦Vous n'avez aucun contrat en cours.¦Du hast keine laufenden Aufträge.
line¦[%s] %s: %s ×%s¦[%s] %s : %s ×%s¦[%s] %s: %s ×%s
line_simple¦[%s] %s ×%s¦[%s] %s ×%s¦[%s] %s ×%s
rewards¦%s esmeraldas · %s XP de classe · +%s reputação¦%s émeraudes · %s XP de rôle · +%s réputation¦%s Smaragde · %s Rollen-EP · +%s Ruf
reward.fragments¦ · %s fragmentos de alma¦ · %s fragments d'âme¦ · %s Seelensplitter
reward.voucher¦ · vale de arsenal¦ · bon d'armurerie¦ · Rüstkammergutschein
reward.emblem¦ · emblema de maestria¦ · emblème de maîtrise¦ · Meisterschaftsemblem
action.accept¦Aceitar¦Accepter¦Annehmen
action.abandon¦Abandonar¦Abandonner¦Aufgeben
action.deliver¦Entregar¦Livrer¦Abgeben
action.claim¦Resgatar¦Réclamer¦Abholen
accepted¦Contrato aceito.¦Contrat accepté.¦Auftrag angenommen.
cannot_accept¦Não é possível aceitar esse contrato (já escolhido hoje ou sem espaços livres).¦Impossible d'accepter ce contrat (déjà pris aujourd'hui ou aucun emplacement libre).¦Dieser Auftrag kann nicht angenommen werden (heute schon gewählt oder kein freier Platz).
abandoned¦Contrato abandonado.¦Contrat abandonné.¦Auftrag aufgegeben.
delivered¦Entrega concluída.¦Livraison terminée.¦Lieferung abgeschlossen.
delivery_missing¦Ainda faltam %s × %s para entregar.¦Il vous manque encore %s × %s à livrer.¦Es fehlen noch %s × %s zur Abgabe.
ready¦Contrato concluído! Resgate no Quadro de Contratos.¦Contrat terminé ! Réclamez-le à un Tableau de contrats.¦Auftrag erfüllt! Hole die Belohnung an einer Auftragstafel ab.
claimed¦Contrato resgatado: +%s reputação.¦Contrat réclamé : +%s réputation.¦Auftrag abgerechnet: +%s Ruf.
rank.0¦Aprendiz¦Apprenti¦Lehrling
rank.1¦Oficial¦Compagnon¦Geselle
rank.2¦Veterano¦Vétéran¦Veteran
rank.3¦Mestre¦Maître¦Meister
difficulty.easy¦Fácil¦Facile¦Einfach
difficulty.normal¦Normal¦Normal¦Normal
difficulty.hard¦Difícil¦Difficile¦Schwer
difficulty.elite¦Elite¦Élite¦Elite
difficulty.legendary¦Lendário¦Légendaire¦Legendär
kind.hunt¦Caça¦Chasse¦Jagd
kind.delivery¦Entrega¦Livraison¦Lieferung
kind.fishing¦Pesca¦Pêche¦Angeln
kind.enchanting¦Encantamento¦Enchantement¦Verzaubern
kind.profession¦Ofício (XP)¦Métier (XP)¦Beruf (EP)
kind.forge¦Forjar na Mesa da Guilda¦Forger à la Table de guilde¦Am Gildentisch schmieden
kind.event¦Sobreviver¦Survivre¦Überleben
kind.boss¦Derrotar¦Vaincre¦Besiegen
""")

add('advancement.aptitudes.', """
root.title¦Aptitudes¦Aptitudes¦Aptitudes
root.description¦Habilidades, classes e almas: seu caminho começa no grimório¦Compétences, rôles et âmes : votre voie commence avec le grimoire¦Fertigkeiten, Rollen und Seelen: Dein Pfad beginnt mit dem Grimoire
rest_bonfire.title¦Chama Acesa¦Flamme allumée¦Entfacht
rest_bonfire.description¦Descanse em uma Fogueira¦Reposez-vous à un feu de camp¦Raste an einem Leuchtfeuer
soul_level.title¦Alma Temperada¦Âme trempée¦Gestählte Seele
soul_level.description¦Alcance o nível de alma 10 em uma Fogueira¦Atteignez le niveau d'âme 10 à un feu de camp¦Erreiche Seelenstufe 10 an einem Leuchtfeuer
choose_role.title¦Uma Vocação¦Une vocation¦Eine Berufung
choose_role.description¦Escolha uma classe¦Choisissez un rôle¦Wähle eine Rolle
combo_finisher.title¦Corrente Inquebrável¦Chaîne ininterrompue¦Ungebrochene Kette
combo_finisher.description¦Acerte uma finalização de combo¦Portez un coup final de combo¦Führe einen Komboabschluss aus
evolve_master.title¦Mestre do Ofício¦Maître du métier¦Meister des Fachs
evolve_master.description¦Evolua uma classe para Mestre¦Faites évoluer un rôle au stade Maître¦Entwickle eine Rolle zum Meister
evolve_ultimate.title¦Além da Maestria¦Au-delà de la maîtrise¦Jenseits der Meisterschaft
evolve_ultimate.description¦Evolua uma classe para Definitivo¦Faites évoluer un rôle au stade Ultime¦Entwickle eine Rolle zu Ultimativ
skill_mastery.title¦Ofício de uma Vida¦Métier d'une vie¦Lebenswerk
skill_mastery.description¦Alcance o nível 50 em qualquer habilidade¦Atteignez le niveau 50 dans une compétence¦Erreiche Stufe 50 in einer Fertigkeit
slay_boss.title¦Flagelo dos Ermos¦Fléau des terres sauvages¦Schrecken der Wildnis
slay_boss.description¦Derrote um chefe de torre, santuário ou acampamento¦Vainquez un boss de tour, de sanctuaire ou de camp¦Besiege einen Turm-, Schrein- oder Lagerboss
slay_herald.title¦Amanhecer Após a Escuridão¦Aube après les ténèbres¦Morgen nach der Dunkelheit
slay_herald.description¦Derrote o Arauto do Eclipse¦Vainquez le Héraut de l'Éclipse¦Besiege den Herold der Finsternis
survive_soul_fog.title¦Através da Névoa¦À travers la brume¦Durch den Nebel
survive_soul_fog.description¦Sobreviva à Névoa das Almas até ela se dissipar¦Survivez à une Brume des âmes jusqu'à sa dissipation¦Überlebe einen Seelennebel, bis er sich lichtet
survive_ember_rain.title¦Sob Céus Ardentes¦Sous des cieux ardents¦Unter brennendem Himmel
survive_ember_rain.description¦Sobreviva a uma Chuva de Brasas¦Survivez à une Pluie de braises¦Überlebe einen Glutregen
survive_eclipse.title¦Testemunha do Eclipse¦Témoin de l'Éclipse¦Zeuge der Finsternis
survive_eclipse.description¦Sobreviva a um Eclipse sem cair¦Survivez à une Éclipse sans tomber¦Überlebe eine Finsternis, ohne zu fallen
join_party.title¦A União Faz a Força¦L'union fait la force¦Gemeinsam stark
join_party.description¦Forme um grupo com outro jogador¦Formez un groupe avec un autre joueur¦Gründe mit einem anderen Spieler eine Gruppe
first_contract.title¦Assinado e Selado¦Signé et scellé¦Unterzeichnet und besiegelt
first_contract.description¦Resgate seu primeiro contrato da guilda¦Réclamez votre premier contrat de guilde¦Rechne deinen ersten Gildenauftrag ab
contract_veteran.title¦Veterano da Guilda¦Vétéran de la guilde¦Gildenveteran
contract_veteran.description¦Resgate 10 contratos da guilda¦Réclamez 10 contrats de guilde¦Rechne 10 Gildenaufträge ab
guild_master.title¦Mestre da Guilda¦Maître de guilde¦Gildenmeister
guild_master.description¦Alcance o grau Mestre na guilda (700 de reputação)¦Atteignez le rang Maître dans la guilde (700 de réputation)¦Erreiche den Gildenrang Meister (700 Ruf)
""")

add('aptitudes.', """
accessory.phoenix¦O Amuleto da Fênix traz você de volta à vida!¦L'Amulette du phénix vous ramène à la vie !¦Das Amulett des Phönix bringt dich ins Leben zurück!
fusion.triggered¦Fusão: %s!¦Fusion : %s !¦Fusion: %s!
legacy_runes.refund¦As runas foram retiradas do mod: você recebe %s Fragmento(s) de Alma pelas que estavam em suas armas.¦Les runes ont été retirées du mod : vous recevez %s Fragment(s) d'âme pour celles de vos armes.¦Runen wurden aus der Mod entfernt: Du erhältst %s Seelensplitter für die Runen in deinen Waffen.
weapon.unlocked¦Arma desbloqueada: %s¦Arme débloquée : %s¦Waffe freigeschaltet: %s
weapon.locked¦Você ainda não alcançou essa evolução com esta classe ativa.¦Vous n'avez pas encore atteint cette évolution avec ce rôle actif.¦Du hast diese Entwicklung mit dieser aktiven Rolle noch nicht erreicht.
weapon.already¦Você já possui essa arma (inventário ou baú do Ender).¦Vous possédez déjà cette arme (inventaire ou coffre de l'Ender).¦Du besitzt diese Waffe bereits (Inventar oder Endertruhe).
config.no_permission¦Somente um operador pode alterar a configuração do servidor.¦Seul un opérateur peut modifier la configuration du serveur.¦Nur ein Operator kann die Serverkonfiguration ändern.
config.unknown¦Opção desconhecida: %s¦Option inconnue : %s¦Unbekannte Option: %s
config.invalid¦Valor inválido para %s: "%s"¦Valeur invalide pour %s : "%s"¦Ungültiger Wert für %s: "%s"
config.changed¦Configuração: %s = %s¦Configuration : %s = %s¦Konfiguration: %s = %s
config.profile_applied¦Perfil aplicado: %s¦Profil appliqué : %s¦Profil angewendet: %s
""")

add('elite.aptitudes.', """
elite_name¦✦ %s¦✦ %s¦✦ %s
champion_name¦♛ Campeão: %s¦♛ Champion : %s¦♛ Champion: %s
champion_slain¦%s derrotou %s¦%s a vaincu %s¦%s hat %s bezwungen
fast¦Veloz¦Rapide¦Flink
armored¦Blindado¦Blindé¦Gepanzert
vampiric¦Vampírico¦Vampirique¦Vampirisch
brutal¦Brutal¦Brutal¦Brutal
regenerating¦Regenerador¦Régénérant¦Regenerierend
explosive¦Explosivo¦Explosif¦Explosiv
frost¦Gélido¦Glacial¦Frostig
blinking¦Teleportador¦Insaisissable¦Teleportierend
giant¦Gigante¦Géant¦Riesig
""")

add('boss.aptitudes.', """
tower_sentinel¦Sentinela da Torre¦Sentinelle de la tour¦Turmwächter
shrine_oracle¦Oráculo do Santuário¦Oracle du sanctuaire¦Schreinorakel
camp_champion¦Campeão do Acampamento¦Champion du camp¦Lagerchampion
phase_two¦%s entra na fase II!¦%s entre en phase II !¦%s tritt in Phase II ein!
phase_three¦%s entra na fase final!¦%s entre dans sa phase finale !¦%s tritt in die letzte Phase ein!
defeated¦%s derrotou %s!¦%s a vaincu %s !¦%s hat %s besiegt!
weapon_cores¦Núcleos de despertar: %s/%s (+%s de dano)¦Noyaux d'éveil : %s/%s (+%s dégâts)¦Erweckungskerne: %s/%s (+%s Schaden)
weapon_upgraded¦%s melhorada com +%s de dano.¦%s améliorée de +%s dégâts.¦%s um +%s Schaden verbessert.
weapon_full¦Esta arma de evolução já possui os três núcleos.¦Cette arme d'évolution possède déjà les trois noyaux.¦Diese Entwicklungswaffe enthält bereits alle drei Kerne.
weapon_duplicate¦Esta arma já contém esse núcleo.¦Cette arme contient déjà ce noyau.¦Diese Waffe enthält diesen Kern bereits.
core_hint¦Use na Mesa da Guilda com uma arma de evolução na outra mão.¦Utilisez à la Table de guilde avec une arme d'évolution dans l'autre main.¦Am Gildentisch mit einer Entwicklungswaffe in der anderen Hand benutzen.
eclipse_herald¦Arauto do Eclipse¦Héraut de l'Éclipse¦Herold der Finsternis
""")

add('eclipse.aptitudes.', """
announce¦Amanhã o sol nascerá escurecido… Prepare-se.¦Demain, le soleil se lèvera obscurci… Préparez-vous.¦Morgen geht die Sonne verdunkelt auf… Sei bereit.
start¦☀ O Eclipse começou. A luz se apaga e algo desperta.¦☀ L'Éclipse a commencé. La lumière s'éteint et quelque chose s'éveille.¦☀ Die Finsternis hat begonnen. Das Licht schwindet und etwas regt sich.
phase.penumbra¦A penumbra cobre o mundo.¦La pénombre couvre le monde.¦Halbschatten bedeckt die Welt.
phase.totality¦Totalidade! O sol é um anel de sangue e as hordas avançam.¦Totalité ! Le soleil est un anneau de sang et les hordes avancent.¦Totalität! Die Sonne ist ein Ring aus Blut und die Horden rücken vor.
phase.retreat¦O anel se rompe: o Eclipse recua.¦L'anneau se brise : l'Éclipse se retire.¦Der Ring zerbricht: Die Finsternis weicht zurück.
herald¦O Arauto do Eclipse desceu.¦Le Héraut de l'Éclipse est descendu.¦Der Herold der Finsternis ist herabgestiegen.
end¦O Eclipse terminou. A luz retorna.¦L'Éclipse est terminée. La lumière revient.¦Die Finsternis ist vorbei. Das Licht kehrt zurück.
stopped¦O Eclipse foi interrompido.¦L'Éclipse a été arrêtée.¦Die Finsternis wurde beendet.
survivor¦Você sobreviveu ao Eclipse: recebe experiência de classe e Combate.¦Vous avez survécu à l'Éclipse : vous gagnez de l'expérience de rôle et de Combat.¦Du hast die Finsternis überlebt: Du erhältst Rollen- und Nahkampf-EP.
summon.denied¦Apenas operadores ou o líder do grupo podem convocar o Eclipse com o Astrolábio.¦Seuls les opérateurs ou le chef de groupe peuvent invoquer l'Éclipse avec l'Astrolabe.¦Nur Operatoren oder der Gruppenleiter können die Sonnenfinsternis mit dem Astrolabium beschwören.
summon.wrong_world¦O ritual só funciona no Mundo Normal.¦Le rituel ne fonctionne que dans le Monde normal.¦Das Ritual funktioniert nur in der Oberwelt.
summon.busy¦Já há outro evento do mundo em andamento.¦Un autre événement du monde est déjà en cours.¦Es läuft bereits ein anderes Weltereignis.
summon.countdown_start¦🔔 %s convocou o Eclipse. Começa em %s segundos: preparem-se.¦🔔 %s a invoqué l’Éclipse. Elle commence dans %s secondes : préparez-vous.¦🔔 %s hat die Sonnenfinsternis beschworen. Sie beginnt in %s Sekunden: macht euch bereit.
summon.countdown¦🔔 O Eclipse começa em %s…¦🔔 L’Éclipse commence dans %s…¦🔔 Die Sonnenfinsternis beginnt in %s…
summon.cooldown¦O céu ainda não se recuperou. Espere mais %d dia(s) de jogo.¦Le ciel ne s'est pas encore remis. Attendez encore %d jour(s) de jeu.¦Der Himmel hat sich noch nicht erholt. Warte noch %d Spieltag(e).
phase_name.none¦sem eclipse¦aucune éclipse¦keine Finsternis
phase_name.penumbra¦Penumbra¦Pénombre¦Halbschatten
phase_name.totality¦Totalidade¦Totalité¦Totalität
phase_name.retreat¦Recuo¦Retrait¦Rückzug
hud¦Eclipse · %s¦Éclipse · %s¦Finsternis · %s
status.active¦Há um Eclipse em andamento (fase: %s).¦Une Éclipse est en cours (phase : %s).¦Eine Finsternis läuft (Phase: %s).
command.started¦Eclipse iniciado.¦Éclipse démarrée.¦Finsternis gestartet.
command.stopped¦Eclipse interrompido.¦Éclipse arrêtée.¦Finsternis beendet.
command.already_active¦Já há um Eclipse em andamento.¦Une Éclipse est déjà en cours.¦Es läuft bereits eine Finsternis.
command.not_active¦Não há Eclipse em andamento.¦Aucune Éclipse en cours.¦Es läuft keine Finsternis.
""")

add('event.aptitudes.', """
eclipse.name¦O Eclipse¦L'Éclipse¦Die Finsternis
soul_fog.name¦Névoa das Almas¦Brume des âmes¦Seelennebel
soul_fog.announce¦Esta noite a névoa trará aqueles que não descansam…¦Cette nuit, la brume amènera ceux qui ne reposent pas…¦Heute Nacht bringt der Nebel jene, die nicht ruhen…
soul_fog.start¦A Névoa das Almas cobre o mundo. Algo se move na neblina.¦La Brume des âmes couvre le monde. Quelque chose bouge dans la brume.¦Seelennebel bedeckt die Welt. Etwas bewegt sich im Dunst.
soul_fog.end¦A névoa se dissipa.¦La brume se dissipe.¦Der Nebel lichtet sich.
soul_fog.stopped¦A Névoa das Almas foi interrompida.¦La Brume des âmes a été arrêtée.¦Der Seelennebel wurde beendet.
soul_fog.villager_start¦«Os mortos estão se levantando… Cuidado, a névoa já cobre estas terras.»¦« Les morts se relèvent… Prenez garde, la brume recouvre déjà ces terres. »¦„Die Toten erheben sich… Gebt Acht, der Nebel bedeckt schon diese Lande.“
soul_fog.villager_wait¦«Os mortos se foram, mas voltarão.»¦« Les morts sont partis, mais ils reviendront. »¦„Die Toten sind fort, aber sie werden wiederkehren.“
soul_fog.villager_busy¦«Agora não posso falar disso… algo mais se agita lá fora.»¦« Je ne peux pas en parler maintenant… autre chose s'agite là-dehors. »¦„Darüber kann ich jetzt nicht sprechen… draußen regt sich etwas anderes.“
ember_rain.name¦Chuva de Brasas¦Pluie de braises¦Glutregen
ember_rain.announce¦Amanhã o céu vai arder. Busque abrigo… ou minério.¦Demain, le ciel brûlera. Cherchez un abri… ou du minerai.¦Morgen brennt der Himmel. Suche Schutz… oder Erz.
ember_rain.start¦Chuva de Brasas! Meteoros estão caindo: afaste-se dos rastros de fogo.¦Pluie de braises ! Des météores tombent : éloignez-vous des traînées de feu.¦Glutregen! Meteore fallen: Halte dich von den Feuerschweifen fern.
ember_rain.end¦O céu se acalma: a Chuva de Brasas terminou.¦Le ciel s'apaise : la Pluie de braises est terminée.¦Der Himmel beruhigt sich: Der Glutregen ist vorbei.
ember_rain.stopped¦A Chuva de Brasas foi interrompida.¦La Pluie de braises a été arrêtée.¦Der Glutregen wurde beendet.
status.active¦Evento em andamento: %s.¦Événement en cours : %s.¦Laufendes Ereignis: %s.
status.next¦Próximo evento: %s, em %s dias.¦Prochain événement : %s, dans %s jours.¦Nächstes Ereignis: %s, in %s Tagen.
status.none¦Nenhum evento está ativado na configuração.¦Aucun événement n'est activé dans la configuration.¦In der Konfiguration sind keine Ereignisse aktiviert.
command.unknown¦Evento desconhecido: %s (eclipse, soul_fog, ember_rain).¦Événement inconnu : %s (eclipse, soul_fog, ember_rain).¦Unbekanntes Ereignis: %s (eclipse, soul_fog, ember_rain).
command.busy¦Já há um evento em andamento.¦Un événement est déjà en cours.¦Es läuft bereits ein Ereignis.
command.started¦Evento iniciado: %s.¦Événement démarré : %s.¦Ereignis gestartet: %s.
command.stopped¦Evento interrompido.¦Événement arrêté.¦Ereignis beendet.
command.none¦Não há evento em andamento.¦Aucun événement en cours.¦Es läuft kein Ereignis.
""")

add('subtitles.aptitudes.', """
eclipse_announce¦Sino distante do Eclipse¦Cloche lointaine de l'Éclipse¦Ferne Finsternisglocke
eclipse_start¦O sol se apaga¦Le soleil s'efface¦Die Sonne verblasst
eclipse_totality¦Totalidade do Eclipse¦Totalité de l'Éclipse¦Totale Finsternis
herald_spawn¦O Arauto chega¦Le Héraut arrive¦Der Herold erscheint
combo_finisher¦Finalização de combo¦Coup final de combo¦Komboabschluss
ui_metal_select¦Clique metálico¦Clic métallique¦Metallklick
ui_metal_unlock¦Desbloqueio metálico¦Déverrouillage métallique¦Metallfreischaltung
ui_metal_denied¦Metal bloqueado¦Métal verrouillé¦Metall gesperrt
keystone_carnage¦Carnificina: batimento cardíaco¦Carnage : battement de cœur¦Blutbad: Herzschlag
keystone_bulwark¦Baluarte: escudo¦Rempart : bouclier¦Bollwerk: Schild
keystone_overload¦Sobrecarga: descarga¦Surcharge : décharge¦Überladung: Entladung
keystone_detonation¦Detonação: explosão¦Détonation : explosion¦Detonation: Explosion
keystone_contagion¦Contágio: borbulhar¦Contagion : bouillonnement¦Ansteckung: Blubbern
keystone_legion¦Legião: coro¦Légion : chœur¦Legion: Chor
keystone_specter¦Espectro: sussurro¦Spectre : murmure¦Gespenst: Flüstern
keystone_fortune¦Fortuna: moedas¦Fortune : pièces¦Glück: Münzen
keystone_tempest¦Tempestade: faísca¦Tempête : étincelle¦Sturm: Funke
keystone_sanctuary¦Santuário: cura¦Sanctuaire : soin¦Zuflucht: Heilung
""")

add('keystone.aptitudes.', """
carnage¦Carnificina¦Carnage¦Blutbad
carnage.desc¦Cada vez que você abate um inimigo, recupera 10% da vida máxima e recebe Pressa II por 5 s.¦Chaque fois que vous tuez un ennemi, vous récupérez 10% de votre santé maximale et gagnez Célérité II pendant 5 s.¦Jedes Mal, wenn du einen Feind tötest, heilst du 10% deines maximalen Lebens und erhältst Eile II für 5 s.
bulwark¦Baluarte¦Rempart¦Bollwerk
bulwark.desc¦Se sua vida cair abaixo de 30%, você ganha 8 de absorção e Resistência I por 6 s. Recarrega em 60 s.¦Si votre santé passe sous 30%, vous gagnez 8 d'absorption et Résistance I pendant 6 s. Se recharge en 60 s.¦Fällt dein Leben unter 30%, erhältst du 8 Absorption und Resistenz I für 6 s. Lädt in 60 s wieder auf.
overload¦Sobrecarga¦Surcharge¦Überladung
overload.desc¦A cada 4 habilidades que você usa, uma não custa mana e tem a recarga reduzida pela metade.¦Une capacité sur 4 que vous lancez ne coûte aucun mana et voit sa recharge divisée par deux.¦Jede 4. Fähigkeit, die du wirkst, kostet kein Mana und hat halbierte Abklingzeit.
detonation¦Detonação¦Détonation¦Detonation
detonation.desc¦Cada inimigo que você abate explode e causa 4 de dano em até 3 blocos. Nunca quebra blocos nem fere seus aliados.¦Chaque ennemi que vous tuez explose et inflige 4 dégâts dans un rayon de 3 blocs. Ne casse jamais de blocs et ne blesse pas vos alliés.¦Jeder Feind, den du tötest, explodiert und verursacht 4 Schaden im Umkreis von 3 Blöcken. Zerstört nie Blöcke und trifft nie Verbündete.
contagion¦Contágio¦Contagion¦Ansteckung
contagion.desc¦Cada vez que você abate um inimigo, o veneno, a lentidão, o definhamento e o fogo dele passam para 2 inimigos próximos.¦Chaque fois que vous tuez un ennemi, son poison, sa lenteur, son flétrissement et son feu passent à 2 ennemis proches.¦Jedes Mal, wenn du einen Feind tötest, gehen sein Gift, seine Langsamkeit, seine Ausdörrung und sein Feuer auf 2 nahe Feinde über.
legion¦Legião¦Légion¦Legion
legion.desc¦Você pode ter 1 servo a mais, e seus servos te curam com 10% do dano que causam.¦Vous pouvez avoir 1 serviteur de plus, et vos serviteurs vous soignent de 10% des dégâts qu'ils infligent.¦Du kannst 1 Diener mehr haben, und deine Diener heilen dich um 10% des Schadens, den sie verursachen.
specter¦Espectro¦Spectre¦Gespenst
specter.desc¦+5% de esquiva. Depois de esquivar, seu próximo golpe em até 3 s é um crítico garantido.¦+5% d'esquive. Après une esquive, votre prochain coup dans les 3 s est un critique garanti.¦+5% Ausweichen. Nach dem Ausweichen trifft dein nächster Schlag innerhalb von 3 s garantiert kritisch.
fortune¦Fortuna¦Fortune¦Glück
fortune.desc¦Abater criaturas tem 25% de chance de dar saque extra, e abater elites, 10% de chance de dar uma esmeralda.¦Tuer des créatures a 25% de chance de donner du butin supplémentaire, et tuer des élites 10% de chance de donner une émeraude.¦Das Töten von Kreaturen hat 25% Chance auf zusätzliche Beute, das Töten von Elitegegnern 10% Chance auf einen Smaragd.
tempest¦Tempestade¦Tempête¦Sturm
tempest.desc¦Seus críticos (e 15% dos seus outros golpes) lançam uma faísca que causa 3 de dano a outro inimigo próximo (1 s de recarga).¦Vos coups critiques (et 15% de vos autres coups) lancent une étincelle qui inflige 3 dégâts à un autre ennemi proche (recharge de 1 s).¦Deine kritischen Treffer (und 15% deiner übrigen Treffer) schleudern einen Funken, der einem weiteren nahen Feind 3 Schaden zufügt (1 s Abklingzeit).
sanctuary¦Santuário¦Sanctuaire¦Zuflucht
sanctuary.desc¦A cada 5 s, você e os aliados do grupo a até 8 blocos recuperam 2 de vida.¦Toutes les 5 s, vous et les alliés du groupe à moins de 8 blocs récupérez 2 points de santé.¦Alle 5 s heilen du und Gruppenverbündete im Umkreis von 8 Blöcken 2 Leben.
""", KEYSTONE_TEXT)

add('tutorial.aptitudes.', """
step.guide¦Obtenha o Grimório de Aptitudes¦Obtenez le Grimoire d'Aptitudes¦Erhalte das Aptitudes-Grimoire
step.bonfire¦Suba de nível em uma Fogueira¦Montez de niveau à un feu de camp¦Steige an einem Leuchtfeuer auf
step.primary_role¦Escolha sua classe principal¦Choisissez votre rôle principal¦Wähle deine Hauptrolle
step.active¦Use uma habilidade ativa com sucesso¦Utilisez une capacité active avec succès¦Nutze eine aktive Fähigkeit erfolgreich
step.combo¦Acerte um combo de 5 golpes¦Réussissez un combo de 5 coups¦Erziele eine Kombo mit 5 Treffern
step.guild_craft¦Fabrique na Mesa da Guilda¦Fabriquez à la Table de guilde¦Stelle etwas am Gildentisch her
status¦Tutorial %s. Passos: %d/%d; recompensas: %d/%d.¦Tutoriel %s. Étapes : %d/%d ; récompenses : %d/%d.¦Tutorial %s. Schritte: %d/%d; Belohnungen: %d/%d.
state.active¦em andamento¦en cours¦in Arbeit
state.completed¦concluído¦terminé¦abgeschlossen
state.skipped¦ignorado¦ignoré¦übersprungen
next¦Passo %d/%d: %s¦Étape %d/%d : %s¦Schritt %d/%d: %s
pending¦Recompensas pendentes: %d. São entregues em ordem quando os passos anteriores são concluídos e há espaço no inventário.¦Récompenses en attente : %d. Elles sont livrées dans l'ordre une fois les étapes précédentes terminées et de la place disponible dans l'inventaire.¦Ausstehende Belohnungen: %d. Sie werden der Reihe nach vergeben, sobald vorherige Schritte erledigt sind und Platz im Inventar ist.
skipped¦Tutorial ignorado permanentemente. As recompensas pendentes foram perdidas.¦Tutoriel ignoré définitivement. Les récompenses en attente sont perdues.¦Tutorial dauerhaft übersprungen. Ausstehende Belohnungen verfallen.
already_skipped¦O tutorial já foi ignorado.¦Le tutoriel est déjà ignoré.¦Das Tutorial wurde bereits übersprungen.
hud¦Tutorial · %d/%d¦Tutoriel · %d/%d¦Tutorial · %d/%d
hud.pending¦Libere espaço no inventário (%d).¦Libérez de la place dans l'inventaire (%d).¦Schaffe Platz im Inventar (%d).
""")

add('mastery.aptitudes.', """
card¦M%d¦M%d¦M%d
roles¦Classes M %d/%d¦Rôles M %d/%d¦Rollen M %d/%d
roles_hint¦Principal / secundária; bônus no nível máximo (mín. 50).¦Principal / secondaire ; bonus au niveau maximal (min. 50).¦Haupt- / Nebenrolle; Bonus auf Maximalstufe (mind. 50).
skill¦Maestria: %d pontos · +%s%% nas passivas¦Maîtrise : %d points · +%s%% aux passifs¦Meisterschaft: %d Punkte · +%s%% auf passive Boni
role¦%s: M%d · +%s%% de eficiência de energia¦%s : M%d · +%s%% d'efficacité énergétique¦%s: M%d · +%s%% Energieeffizienz
xp¦XP de maestria: %s / %s¦XP de maîtrise : %s / %s¦Meisterschafts-EP: %s / %s
limit¦Limite de pontos de maestria alcançado.¦Limite de points de maîtrise atteinte.¦Meisterschaftspunktelimit erreicht.
""")

add('threat.aptitudes.', """
hud¦Ameaça: %s¦Menace : %s¦Bedrohung: %s
ring.0¦Zona tranquila¦Zone calme¦Ruhige Zone
ring.1¦I¦I¦I
ring.2¦II¦II¦II
ring.3¦III¦III¦III
ring.4¦IV¦IV¦IV
ring.5¦V¦V¦V
""")

add('screen.aptitudes.tree.', """
tab_talents¦Talentos¦Talents¦Talente
rank¦Grau %s/%s¦Rang %s/%s¦Rang %s/%s
""")

add('', """
""")

add('forge.aptitudes.', """
reforge¦Reforjar arma¦Reforger l’arme¦Waffe umschmieden
temper¦Temperar arma¦Tremper l’arme¦Waffe härten
confirm¦Confirmar¦Confirmer¦Bestätigen
empty_grid¦Esvazie a grade e solte o item do cursor.¦Videz la grille et déposez l’objet du curseur.¦Leere das Raster und lege den Gegenstand am Mauszeiger ab.
temper_unavailable¦Descanse em uma Fogueira acessível no modo Sobrevivência ou Aventura para temperar uma arma.¦Reposez-vous à un feu de camp accessible en Survie ou en Aventure pour tremper une arme.¦Raste im Überlebens- oder Abenteuermodus an einem erreichbaren Leuchtfeuer, um eine Waffe zu härten.
input.weapon¦Arma¦Arme¦Waffe
input.essence¦Essência¦Essence¦Essenz
input.heart¦Coração¦Cœur¦Herz
input.shards¦Fragmentos¦Fragments¦Splitter
current¦Atual · %s¦Actuel · %s¦Aktuell · %s
result¦Resultado · %s¦Résultat · %s¦Ergebnis · %s
none¦Sem afixo¦Sans affixe¦Ohne Affix
affix¦%1$s %2$s¦%1$s %2$s¦%1$s %2$s
profile.reserve¦Reserva¦Réserve¦Reserve
profile.impetus¦Impulso¦Élan¦Schwung
effect.reserve¦−%s%% custo¦−%s%% coût¦−%s%% Kosten
effect.impetus¦+%s%% recurso¦+%s%% ressource¦+%s%% Ressource
hint.reserve¦As habilidades ativas equipadas desta classe gastam menos energia com a arma na mão principal.¦Les capacités actives équipées de ce rôle coûtent moins d’énergie avec cette arme en main principale.¦Ausgerüstete aktive Fähigkeiten dieser Rolle kosten weniger Energie, solange du die Waffe in der Haupthand hältst.
hint.impetus¦Acertos válidos com esta arma contra criaturas hostis geram mais recurso desta classe.¦Les coups valides de cette arme contre les créatures hostiles donnent plus de ressource à ce rôle.¦Gültige Treffer mit dieser Waffe gegen feindliche Kreaturen gewähren mehr Rollenressource.
status.no_weapon¦Coloque uma arma de evolução.¦Placez une arme d’évolution.¦Lege eine Entwicklungswaffe ein.
status.wrong_role¦Ative a classe da arma e desbloqueie sua evolução.¦Activez le rôle de l’arme et débloquez son évolution.¦Aktiviere die Rolle der Waffe und schalte ihre Entwicklung frei.
status.same_affix¦A arma já tem esse afixo.¦L’arme possède déjà cet affixe.¦Die Waffe hat dieses Affix bereits.
status.needs_reforge¦Reforje a arma na Mesa da Guilda primeiro.¦Reforgez d’abord l’arme à la Table de guilde.¦Schmiede die Waffe zuerst am Gildentisch um.
status.max_rank¦A têmpera já está no grau II.¦La trempe est déjà au rang II.¦Die Waffe ist bereits auf Rang II gehärtet.
status.missing¦Adicione os ingredientes necessários.¦Ajoutez les ingrédients requis.¦Lege die benötigten Zutaten ein.
status.ready¦Pronto para confirmar.¦Prêt à confirmer.¦Bereit zur Bestätigung.
""")

add('hud.aptitudes.boss.', """
phase¦Fase %s¦Phase %s¦Phase %s
health¦%s%%¦%s %%¦%s %%
more¦+%s por perto¦+%s à proximité¦+%s in der Nähe
""")

add('screen.aptitudes.hud.', """
layout¦Disposição¦Disposition¦Anordnung
indicators¦Indicadores¦Indicateurs¦Anzeigen
minimal¦Modo minimalista¦Mode minimaliste¦Minimalmodus
animations¦Animações da interface¦Animations de l’interface¦HUD-Animationen
preset.classic¦Clássico¦Classique¦Klassisch
preset.centered¦Centralizado¦Centré¦Zentriert
preset.compact¦Compacto¦Compact¦Kompakt
""")

add('', """
flask.aptitudes.open¦Frascos¦Fioles¦Phiolen
flask.aptitudes.title¦Melhorar frascos¦Améliorer les fioles¦Phiolen verbessern
flask.aptitudes.input.flask¦Frasco¦Fiole¦Phiole
flask.aptitudes.input.core¦Núcleo¦Noyau¦Bosskern
flask.aptitudes.insert¦Coloque um frasco de Estus ou Éter.¦Insérez une fiole d’Estus ou d’éther.¦Lege eine Estus- oder Ätherphiole ein.
flask.aptitudes.limit¦Limite de melhoria atingido.¦Limite d’amélioration atteinte.¦Aufwertungslimit erreicht.
flask.aptitudes.unavailable¦Descanse em uma fogueira próxima no Sobrevivência para melhorar frascos.¦Reposez-vous à un feu de camp proche en Survie pour améliorer les fioles.¦Raste im Überlebensmodus an einem nahen Leuchtfeuer, um Phiolen zu verbessern.
flask.aptitudes.current¦Atual · Grau %s · %s cargas · %s¦Actuel · Rang %s · %s charges · %s¦Aktuell · Rang %s · %s Ladungen · %s
flask.aptitudes.next¦Melhoria · Grau %s · %s cargas · %s¦Après · Rang %s · %s charges · %s¦Danach · Rang %s · %s Ladungen · %s
item.aptitudes.flask.rank¦Grau de melhoria %s¦Rang d’amélioration %s¦Aufwertungsrang %s
item.aptitudes.flask.estus_recovery¦Cura %s PV¦Rend %s PV¦Heilt %s LP
item.aptitudes.flask.ether_recovery¦Recupera %s%% de mana¦Rend %s %% de mana¦Stellt %s %% Mana wieder her
item.aptitudes.flask.regeneration¦Regeneração breve¦Régénération brève¦Kurze Regeneration
""")

add('', """
block.aptitudes.arena_fog¦Névoa da arena¦Brume d’arène¦Arenanebel
subtitles.aptitudes.arena_theme¦O tema da arena começa¦Le thème de l’arène commence¦Das Arenathema beginnt
""")

# v61 (K3): grimorio, bestiario, buscador, marcadores y progreso.
add('', """
key.aptitudes.guide_lookup¦Ver no grimório (inventário)¦Voir dans le grimoire (inventaire)¦Im Grimoire ansehen (Inventar)
screen.aptitudes.guide.lookup¦%s: ver no grimório¦%s : voir dans le grimoire¦%s: im Grimoire ansehen
screen.aptitudes.guide.tab.bestiary¦Bestiário¦Bestiaire¦Bestiarium
screen.aptitudes.guide.tab.progress¦Progresso¦Progression¦Fortschritt
screen.aptitudes.guide.tab.search¦Buscar no grimório¦Chercher dans le grimoire¦Im Grimoire suchen
screen.aptitudes.guide.tab.bookmarks¦Marcadores¦Signets¦Lesezeichen
screen.aptitudes.guide.tab.lore¦Crônicas¦Chroniques¦Chroniken
screen.aptitudes.guide.lore.count¦%s/%s lidas¦%s/%s lues¦%s/%s gelesen
screen.aptitudes.guide.lore.kind.lore¦Lore¦Savoir¦Wissen
screen.aptitudes.guide.lore.kind.chronicle¦Crônica¦Chronique¦Chronik
screen.aptitudes.guide.lore.locked¦Bloqueada · continue explorando¦Verrouillée · continuez d’explorer¦Gesperrt · weiter erkunden
screen.aptitudes.guide.lore.partial¦Registro incompleto. O resto está sob o templo.¦Récit incomplet. La suite repose sous le temple.¦Unvollständige Aufzeichnung. Der Rest liegt unter dem Tempel.
screen.aptitudes.guide.tab.tutorial¦Capítulo recomendado · %s¦Chapitre recommandé · %s¦Empfohlenes Kapitel · %s
screen.aptitudes.guide.tutorial¦Tutorial %s/%s: %s¦Tutoriel %s/%s : %s¦Tutorial %s/%s: %s
screen.aptitudes.guide.bookmark.add¦Adicionar marcador¦Ajouter un signet¦Lesezeichen hinzufügen
screen.aptitudes.guide.bookmark.remove¦Remover marcador¦Retirer le signet¦Lesezeichen entfernen
screen.aptitudes.guide.bookmarks.count¦%s/%s salvos¦%s/%s enregistrés¦%s/%s gespeichert
screen.aptitudes.guide.bookmarks.empty¦Ainda não há marcadores. Clique em ☆ em um capítulo, item, criatura ou classe para salvá-lo aqui.¦Aucun signet pour l'instant. Cliquez sur ☆ dans un chapitre, un objet, une créature ou un rôle pour l'enregistrer ici.¦Noch keine Lesezeichen. Klicke auf ☆ bei einem Kapitel, Gegenstand, einer Kreatur oder Rolle, um sie hier zu speichern.
screen.aptitudes.guide.bestiary.count¦%s/%s páginas descobertas¦%s/%s pages découvertes¦%s/%s Seiten entdeckt
screen.aptitudes.guide.progress.total¦Progresso total: %s%%¦Progression totale : %s %%¦Gesamtfortschritt: %s %%
screen.aptitudes.guide.progress.waiting¦Aguardando dados do servidor…¦En attente des données du serveur…¦Warte auf Serverdaten…
screen.aptitudes.guide.progress.achievements¦Conquistas¦Succès¦Erfolge
screen.aptitudes.guide.progress.bestiary¦Páginas do bestiário¦Pages du bestiaire¦Bestiariumsseiten
screen.aptitudes.guide.progress.bosses¦Chefes derrotados¦Boss vaincus¦Besiegte Bosse
screen.aptitudes.guide.progress.steps¦Degraus de caminho¦Paliers de voie¦Pfadstufen
screen.aptitudes.guide.progress.keystones¦Pedras angulares¦Pierres angulaires¦Schlüsselsteine
screen.aptitudes.guide.progress.value¦%s/%s · %s%%¦%s/%s · %s %%¦%s/%s · %s %%
screen.aptitudes.guide.search.empty¦Digite para buscar capítulos, itens, criaturas descobertas e classes.¦Tapez pour chercher des chapitres, objets, créatures découvertes et rôles.¦Tippe, um Kapitel, Gegenstände, entdeckte Kreaturen und Rollen zu suchen.
screen.aptitudes.guide.search.none¦Nenhum resultado.¦Aucun résultat.¦Keine Ergebnisse.
screen.aptitudes.guide.kind.chapter¦Capítulo¦Chapitre¦Kapitel
screen.aptitudes.guide.kind.item¦Item¦Objet¦Gegenstand
screen.aptitudes.guide.kind.beast¦Bestiário¦Bestiaire¦Bestiarium
screen.aptitudes.guide.kind.role¦Caminhos¦Voies¦Pfade
screen.aptitudes.guide.kind.missing¦Indisponível¦Indisponible¦Nicht verfügbar
screen.aptitudes.guide.role.click¦Clique: ver seus caminhos¦Clic : voir ses voies¦Klick: Pfade ansehen
screen.aptitudes.guide.role.paths¦Caminhos · %s¦Voies · %s¦Pfade · %s
screen.aptitudes.guide.role.chosen¦seu caminho¦votre voie¦dein Pfad
screen.aptitudes.guide.role.step¦Degrau %s · nível %s¦Palier %s · niveau %s¦Stufe %s · Level %s
bestiary.aptitudes.unlocked¦Bestiário: nova página — %s¦Bestiaire : nouvelle page — %s¦Bestiarium: neue Seite — %s
bestiary.aptitudes.locked¦???¦???¦???
bestiary.aptitudes.locked.hint¦Derrote esta criatura para desbloquear sua página.¦Vainquez cette créature pour débloquer sa page.¦Besiege diese Kreatur, um ihre Seite freizuschalten.
bestiary.aptitudes.kills¦Derrotadas: %s¦Vaincues : %s¦Besiegt: %s
bestiary.aptitudes.stats¦Vida %s · Armadura %s · Dano %s¦Vie %s · Armure %s · Dégâts %s¦Leben %s · Rüstung %s · Schaden %s
bestiary.aptitudes.boss_stats¦Chefe: atributos de elite reforçados¦Boss : statistiques d'élite renforcées¦Boss: verstärkte Elitewerte
bestiary.aptitudes.drops¦Saque¦Butin¦Beute
bestiary.aptitudes.custodio.tip¦Guardião de pedra e cobre de um templo. Não vaga: defende suas câmaras. Golpes lentos e pesados; esquive após cada golpe.¦Gardien de pierre et de cuivre d’un temple. Il ne rôde pas : il défend ses chambres. Coups lents et lourds ; esquivez après chaque coup.¦Wächter aus Stein und Kupfer eines Tempels. Er streift nicht umher: Er verteidigt seine Kammern. Langsame, schwere Schläge; weiche nach jedem Hieb aus.
bestiary.aptitudes.reveal¦%s abates a mais para revelar¦%s victoires de plus pour révéler¦Noch %s Siege, um dies zu enthüllen
bestiary.aptitudes.reveal.one¦1 abate a mais para revelar¦1 victoire de plus pour révéler¦Noch 1 Sieg, um dies zu enthüllen
bestiary.aptitudes.section.tips¦Dicas¦Conseils¦Tipps
bestiary.aptitudes.section.lore¦Lenda¦Légende¦Legende
bestiary.aptitudes.osario_quebrado.lore¦Ele arrasta ossos e terra de uma sepultura inacabada. Um luto antigo ainda mantém os restos unidos.¦Il traîne les os et la terre d’une sépulture inachevée. Un vieux deuil lie encore ces restes.¦Es schleift Knochen und Erde aus einem unvollendeten Grab mit sich. Eine alte Trauer hält die Überreste noch zusammen.
bestiary.aptitudes.errante_velado.lore¦Uma alma perdida na névoa que vaga até o amanhecer dissolvê-la.¦Une âme perdue dans la brume qui erre jusqu’à ce que l’aube la dissolve.¦Eine im Nebel verlorene Seele, die umherirrt, bis die Morgendämmerung sie auflöst.
bestiary.aptitudes.escorificador_hierro.lore¦Escória e ferro com vontade própria pela chuva de brasas; não forja nada, só queima.¦Scories et fer dotés d’une volonté par la pluie de braises ; il ne forge rien, il ne fait que brûler.¦Schlacke und Eisen, denen der Funkenregen einen Willen gab; es schmiedet nichts, es brennt nur.
bestiary.aptitudes.custodio.lore¦Do seu corpo de pedra pendem quatro chaves e ele ainda lembra o juramento de guardar as câmaras do templo.¦Quatre clés pendent à son corps de pierre, et il se souvient encore du serment de garder les chambres du temple.¦Vier Schlüssel hängen an seinem steinernen Körper, und er erinnert sich noch an den Eid, die Kammern des Tempels zu bewachen.
bestiary.aptitudes.faceless_colossus.lore¦A armadura do Marechal, sem rosto. Um Eco preso ao metal ainda a move, e nunca soube por quê.¦L’armure du Maréchal, sans visage. Un Écho lié au métal l’anime encore, et il n’a jamais su pourquoi.¦Die Rüstung des Marschalls, ohne Gesicht. Ein an das Metall gebundenes Echo bewegt sie noch, und es hat nie erfahren, warum.
bestiary.aptitudes.dismantled_guardian.lore¦Um guardião desmontado peça por peça; cada peça ainda obedece, mas já não juntas.¦Un gardien démonté pièce par pièce ; chaque pièce obéit encore, mais plus ensemble.¦Ein Wächter, Stück für Stück zerlegt; jedes Teil gehorcht noch, aber nicht mehr gemeinsam.
bestiary.aptitudes.ancient_automaton.lore¦Engrenagens mais velhas que o reino mais antigo, ainda contando um tempo que acabou há muito.¦Des engrenages plus vieux que le plus ancien royaume, comptant encore un temps révolu depuis longtemps.¦Zahnräder, älter als das älteste Königreich, die noch immer eine längst vergangene Zeit zählen.
bestiary.aptitudes.boss_tower_sentinel.lore¦Vigia da torre para que ninguém volte a descer o mesmo.¦Il veille depuis la tour pour que nul ne redescende le même.¦Es wacht vom Turm aus, damit niemand unverändert wieder hinabsteigt.
bestiary.aptitudes.boss_shrine_oracle.lore¦O oráculo responde a toda pergunta, e cada resposta custa algo.¦L’oracle répond à toute question, et chaque réponse coûte quelque chose.¦Das Orakel beantwortet jede Frage, und jede Antwort kostet etwas.
bestiary.aptitudes.boss_camp_champion.lore¦Campeão de um acampamento que perdeu sua guerra e ainda não percebeu.¦Champion d’un camp qui a perdu sa guerre sans s’en être encore aperçu.¦Champion eines Lagers, das seinen Krieg verloren und es noch nicht bemerkt hat.
bestiary.aptitudes.boss_eclipse_herald.lore¦Ergue-se quando o sol se apaga e anuncia o que vem depois.¦Il se dresse quand le soleil s’éteint et annonce ce qui vient ensuite.¦Es erhebt sich, wenn die Sonne erlischt, und kündigt an, was danach kommt.
bestiary.aptitudes.elite.lore¦Marcada por um poder que não é seu, luta com mais força que a criatura que foi.¦Marquée par un pouvoir qui n’est pas le sien, elle se bat plus fort que la créature qu’elle fut.¦Von einer fremden Macht gezeichnet, kämpft sie härter als die Kreatur, die sie einst war.
bestiary.aptitudes.champion.lore¦A mais forte das marcadas; as outras se curvam diante dela, até na morte.¦La plus forte des marquées ; les autres s’inclinent devant elle, même dans la mort.¦Die Stärkste der Gezeichneten; die anderen beugen sich vor ihr, selbst im Tod.
bestiary.aptitudes.weak.smite¦Vulnerável a Julgamento¦Vulnérable à Châtiment¦Anfällig für Bann
bestiary.aptitudes.affinity.weak¦Fraco contra: %s¦Faible face à : %s¦Schwach gegen: %s
bestiary.aptitudes.affinity.resist¦Resiste a: %s¦Résiste à : %s¦Widersteht: %s
bestiary.aptitudes.weak_point.custodio¦Ponto fraco: núcleo do peito, de frente¦Point faible : noyau du torse, de face¦Schwachpunkt: Brustkern, von vorn
bestiary.aptitudes.weak_point.escorificador¦Ponto fraco: chaminé, pelas costas¦Point faible : cheminée, par derrière¦Schwachpunkt: Schlot, von hinten
bestiary.aptitudes.weak_point.osario¦Ponto fraco: núcleo do tórax, de frente¦Point faible : noyau de la cage thoracique, de face¦Schwachpunkt: Kern im Brustkorb, von vorn
bestiary.aptitudes.weak_point.errante¦Ponto fraco: a cabeça, de qualquer lado¦Point faible : la tête, de n’importe quel côté¦Schwachpunkt: der Kopf, von jeder Seite
bestiary.aptitudes.weak.bane¦Vulnerável a Ruína dos Artrópodes¦Vulnérable à Fléau des arthropodes¦Anfällig für Nemesis der Gliederfüßer
bestiary.aptitudes.weak.impaling¦Vulnerável a Penetração¦Vulnérable à Empalement¦Anfällig für Harpune
bestiary.aptitudes.fire_immune¦Imune ao fogo¦Insensible au feu¦Immun gegen Feuer
bestiary.aptitudes.section.creature¦Criaturas¦Créatures¦Kreaturen
bestiary.aptitudes.section.elite¦Elites¦Élites¦Eliten
bestiary.aptitudes.section.boss¦Chefes¦Boss¦Bosse
bestiary.aptitudes.kind.creature¦Criatura¦Créature¦Kreatur
bestiary.aptitudes.kind.elite¦Elite¦Élite¦Elite
bestiary.aptitudes.kind.boss¦Chefe¦Boss¦Boss
bestiary.aptitudes.region.overworld¦Superfície¦Surface¦Oberwelt
bestiary.aptitudes.region.nether¦Nether¦Nether¦Nether
bestiary.aptitudes.region.end¦O End¦L'End¦Das Ende
bestiary.aptitudes.region.any¦Qualquer dimensão¦Toutes les dimensions¦Jede Dimension
bestiary.aptitudes.elite.name¦Elite¦Élite¦Elite
bestiary.aptitudes.champion.name¦Campeão¦Champion¦Champion
bestiary.aptitudes.elite.tip¦Criatura fortalecida com um ou mais afixos, visíveis em seu nome. Bate mais forte e tem mais vida, mas deixa Essência de elite e fragmentos de alma.¦Créature renforcée par un ou plusieurs affixes visibles dans son nom. Elle frappe plus fort et a plus de vie, mais lâche de l'Essence d'élite et des fragments d'âme.¦Kreatur mit einem oder mehreren Affixen, die in ihrem Namen stehen. Sie schlägt härter zu und hat mehr Leben, lässt aber Eliteessenz und Seelensplitter fallen.
bestiary.aptitudes.champion.tip¦A elite mais forte, com sua própria barra de chefe. Seus afixos se acumulam; ao derrotá-la você ganha um Coração de campeão e às vezes armadura de classe.¦L'élite la plus forte, avec sa propre barre de boss. Ses affixes se cumulent ; la vaincre donne un Cœur de champion et parfois une armure de rôle.¦Die stärkste Elite mit eigener Bossleiste. Ihre Affixe stapeln sich; besiegt gewährt sie ein Championherz und manchmal Rollenrüstung.
bestiary.aptitudes.boss_tower_sentinel.tip¦Guardião do topo das torres. Fica mais forte na fase II; na final marca um círculo ao redor antes de golpear: saia da marca.¦Gardien du sommet des tours. Il se renforce en phase II ; en phase finale, il marque un cercle autour de lui avant de frapper : sortez de la marque.¦Wächter auf der Spitze der Türme. In Phase II wird er stärker; in der letzten Phase markiert er einen Kreis um sich, bevor er zuschlägt: verlasse die Markierung.
bestiary.aptitudes.boss_shrine_oracle.tip¦Feiticeiro dos santuários da Fogueira. Endurece na fase II e na final golpeia em um anel que também desacelera: fique perto, dentro do anel.¦Sorcier des sanctuaires du feu de camp. Il se durcit en phase II et, en phase finale, frappe en anneau en ralentissant : restez près de lui, dans l'anneau.¦Zauberer der Leuchtfeuerschreine. In Phase II wird er zäher, in der letzten Phase schlägt er in einem verlangsamenden Ring zu: bleib nah bei ihm, innerhalb des Rings.
bestiary.aptitudes.boss_camp_champion.tip¦Líder dos acampamentos de saqueadores. Na fase final mira um cone no jogador mais próximo: desvie para o lado ao ver o aviso.¦Chef des camps de pillards. En phase finale, il vise un cône vers le joueur le plus proche : esquivez sur le côté quand l'avertissement apparaît.¦Anführer der Plündererlager. In der letzten Phase zielt er mit einem Kegel auf den nächsten Spieler: weiche seitlich aus, sobald die Warnung erscheint.
bestiary.aptitudes.boss_eclipse_herald.tip¦Surge durante o Eclipse com armadura de netherita. Na fase final libera uma onda ao redor a cada poucos segundos: mova-se e ataque entre os pulsos.¦Apparaît pendant l'Éclipse en armure de netherite. En phase finale, il libère une onde de choc autour de lui toutes les quelques secondes : bougez et frappez entre les impulsions.¦Erscheint während der Finsternis in Netheritrüstung. In der letzten Phase stößt er alle paar Sekunden eine Schockwelle aus: bleib in Bewegung und schlage zwischen den Stößen zu.
""")

# v62 (K4): tooltips de objetos (rol, estadísticas y rareza).
add('', """
item.aptitudes.role_item¦Item de classe: %s¦Objet de rôle : %s¦Rollengegenstand: %s
item.aptitudes.hitscan.stats¦Dano %s · Alcance %s blocos · Recarga %s s¦Dégâts %s · Portée %s blocs · Recharge %s s¦Schaden %s · Reichweite %s Blöcke · Abklingzeit %s s
item.aptitudes.hitscan.lifesteal¦Rouba %s%% do dano como vida¦Vole %s %% des dégâts en vie¦Stiehlt %s %% des Schadens als Leben
item.aptitudes.stats.dps¦≈ %s de dano por segundo¦≈ %s dégâts par seconde¦≈ %s Schaden pro Sekunde
item.aptitudes.rarity.uncommon¦Raridade: incomum¦Rareté : peu commun¦Seltenheit: ungewöhnlich
item.aptitudes.rarity.rare¦Raridade: rara¦Rareté : rare¦Seltenheit: selten
item.aptitudes.rarity.epic¦Raridade: épica¦Rareté : épique¦Seltenheit: episch
""")

# v64 (K6): Templos sellados y Vasos de vida.
add('', """
block.aptitudes.vigil_gate¦Grade da Vigília¦Grille de la Veille¦Gitter der Wache
block.aptitudes.temple_controller¦Controlador do templo¦Contrôleur du temple¦Tempelsteuerung
block.aptitudes.reliquary¦Relicário¦Reliquaire¦Reliquiar
block.aptitudes.custodian_door¦Porta do Custódio¦Porte du Gardien¦Tür des Wächters
block.aptitudes.chamber_door_copper¦Porta de câmara de cobre¦Porte de chambre en cuivre¦Kammertür aus Kupfer
block.aptitudes.chamber_door_iron¦Porta de câmara de ferro¦Porte de chambre en fer¦Kammertür aus Eisen
block.aptitudes.chamber_door_gold¦Porta de câmara de ouro¦Porte de chambre en or¦Kammertür aus Gold
block.aptitudes.chamber_door_diamond¦Porta de câmara de diamante¦Porte de chambre en diamant¦Kammertür aus Diamant
item.aptitudes.custodian_key_copper¦Chave de cobre do Custódio¦Clé de cuivre du Gardien¦Kupferschlüssel des Wächters
item.aptitudes.custodian_key_iron¦Chave de ferro do Custódio¦Clé de fer du Gardien¦Eisenschlüssel des Wächters
item.aptitudes.custodian_key_gold¦Chave de ouro do Custódio¦Clé d'or du Gardien¦Goldschlüssel des Wächters
item.aptitudes.custodian_key_diamond¦Chave de diamante do Custódio¦Clé de diamant du Gardien¦Diamantschlüssel des Wächters
item.aptitudes.custodian_key.tooltip¦Abre uma câmara do templo de onde veio.¦Ouvre une chambre du temple dont elle provient.¦Öffnet eine Kammer des Tempels, aus dem sie stammt.
item.aptitudes.custodian_key.blank¦Não abre nada: não pertence a nenhum templo.¦Elle n'ouvre rien : elle n'appartient à aucun temple.¦Sie öffnet nichts: Sie gehört zu keinem Tempel.
item.aptitudes.life_vessel¦Vaso de vida¦Vase de vie¦Lebensgefäß
item.aptitudes.life_vessel.tooltip¦Use: +1 coração permanente (cada vaso funciona uma vez).¦Utiliser : +1 cœur permanent (chaque vase ne sert qu'une fois).¦Benutzen: +1 dauerhaftes Herz (jedes Gefäß wirkt nur einmal).
entity.aptitudes.temple_guardian¦Guardião do templo¦Gardien du temple¦Tempelwächter
temple.aptitudes.levers_solved¦As alavancas se encaixam no lugar.¦Les leviers s'enclenchent.¦Die Hebel rasten ein.
temple.aptitudes.plates_reset¦O selo rejeita a ordem. Comece de novo.¦Le sceau refuse cet ordre. Recommencez.¦Das Siegel verwirft die Reihenfolge. Fang von vorn an.
temple.aptitudes.awakened¦O selo se rompe: o guardião do templo desperta!¦Le sceau se brise : le gardien du temple s'éveille !¦Das Siegel bricht: Der Tempelwächter erwacht!
temple.aptitudes.guardian_defeated¦O guardião cai. O Relicário já pode ser aberto.¦Le gardien tombe. Le Reliquaire peut maintenant être ouvert.¦Der Wächter fällt. Das Reliquiar lässt sich jetzt öffnen.
temple.aptitudes.stairs_open¦A escada se abre: algo espera lá embaixo.¦L'escalier s'ouvre : quelque chose attend en bas.¦Die Treppe öffnet sich: Unten wartet etwas.
temple.aptitudes.automaton.woke¦Algo antigo desperta no átrio…¦Quelque chose d'ancien s'éveille dans l'atrium…¦Im Atrium regt sich etwas Uraltes…
temple.aptitudes.automaton.down¦O Autômato se cala. Os mecanismos do templo respondem.¦L'Automate se tait. Les mécanismes du temple répondent.¦Der Automat verstummt. Die Mechanismen des Tempels antworten.
temple.aptitudes.door.opened¦A Âncora do Véu se desfaz e a porta do Custódio cede.¦L'Ancre du voile se désagrège et la porte du Gardien cède.¦Der Schleieranker zerfällt und die Tür des Wächters gibt nach.
temple.aptitudes.door.needs_anchor¦A porta não cede. Só uma Âncora do Véu poderia abri-la.¦La porte ne cède pas. Seule une Ancre du voile pourrait l'ouvrir.¦Die Tür gibt nicht nach. Nur ein Schleieranker könnte sie öffnen.
temple.aptitudes.door.not_ready¦A porta ainda dorme. Os mecanismos do templo ainda não responderam.¦La porte dort encore. Les mécanismes du temple n'ont pas encore répondu.¦Die Tür schläft noch. Die Mechanismen des Tempels haben noch nicht geantwortet.
temple.aptitudes.door.already_open¦A porta já está aberta.¦La porte est déjà ouverte.¦Die Tür ist bereits offen.
temple.aptitudes.chamber.not_ready¦O Custódio ainda guarda as chaves desta câmara.¦Le Gardien garde encore les clés de cette chambre.¦Der Wächter hütet noch die Schlüssel dieser Kammer.
temple.aptitudes.chamber.no_key¦Esta porta precisa de uma chave do Custódio.¦Cette porte exige une clé du Gardien.¦Diese Tür braucht einen Schlüssel des Wächters.
temple.aptitudes.chamber.wrong_temple¦Esta chave é de outro templo.¦Cette clé appartient à un autre temple.¦Dieser Schlüssel gehört zu einem anderen Tempel.
temple.aptitudes.chamber.wrong_metal¦A fechadura não encaixa: esta chave é de outro metal.¦La serrure ne correspond pas : cette clé est d'un autre métal.¦Das Schloss passt nicht: Dieser Schlüssel ist aus einem anderen Metall.
temple.aptitudes.chamber.opened¦A fechadura cede e a câmara se abre.¦La serrure cède et la chambre s'ouvre.¦Das Schloss gibt nach und die Kammer öffnet sich.
temple.aptitudes.guardian_defeated_keys¦O Custódio cai e deixa quatro chaves.¦Le Gardien tombe et laisse quatre clés.¦Der Wächter fällt und hinterlässt vier Schlüssel.
temple.aptitudes.trial.gate_open¦A escada para a sala de provas se abre.¦L’escalier vers la salle d’épreuves s’ouvre.¦Die Treppe zur Prüfungshalle öffnet sich.
temple.aptitudes.trial.wave_1¦Primeira prova: os guardiões despertam.¦Première épreuve : les gardiens s’éveillent.¦Erste Prüfung: Die Wächter erwachen.
temple.aptitudes.trial.wave_2¦Segunda prova: chegam mais guardiões.¦Deuxième épreuve : d’autres gardiens arrivent.¦Zweite Prüfung: Weitere Wächter erscheinen.
temple.aptitudes.trial.next_wave¦A primeira onda cai. Prepare-se para a próxima.¦La première vague tombe. Préparez-vous à la suivante.¦Die erste Welle fällt. Macht euch auf die nächste gefasst.
temple.aptitudes.trial.cleared¦Prova superada. O caminho para baixo se abre.¦Épreuve réussie. Le chemin vers le bas s’ouvre.¦Prüfung bestanden. Der Weg nach unten öffnet sich.
temple.aptitudes.reliquary.sealed¦O Relicário está fechado. Ele se abre quando o guardião do templo cair.¦Le Reliquaire est fermé. Il s'ouvre quand le gardien du temple est tombé.¦Das Reliquiar ist geschlossen. Es öffnet sich, sobald der Tempelwächter gefallen ist.
temple.aptitudes.reliquary.opened¦O Relicário se abre.¦Le Reliquaire s'ouvre.¦Das Reliquiar öffnet sich.
temple.aptitudes.reliquary.vessel¦Você recebe um Vaso de vida.¦Vous recevez un Vase de vie.¦Du erhältst ein Lebensgefäß.
temple.aptitudes.reliquary.claimed¦Você já pegou seu vaso deste Relicário.¦Vous avez déjà pris votre vase dans ce Reliquaire.¦Du hast dein Gefäß aus diesem Reliquiar schon genommen.
temple.aptitudes.vessel.used¦Vaso de vida: %s/%s.¦Vase de vie : %s/%s.¦Lebensgefäß: %s/%s.
temple.aptitudes.vessel.limit¦Você já tem o máximo de vasos.¦Vous avez déjà le maximum de vases.¦Du hast bereits die Höchstzahl an Gefäßen.
temple.aptitudes.vessel.duplicate¦Este vaso já foi usado.¦Ce vase a déjà été utilisé.¦Dieses Gefäß wurde bereits benutzt.
temple.aptitudes.vessel.disabled¦Os Vasos de vida estão desativados neste servidor.¦Les Vases de vie sont désactivés sur ce serveur.¦Lebensgefäße sind auf diesem Server deaktiviert.
advancement.aptitudes.temple_opened.title¦Sem selo¦Descellé¦Entsiegelt
advancement.aptitudes.temple_opened.description¦Abra o Relicário de um templo depois de vencer seu guardião.¦Ouvrez le Reliquaire d'un temple après avoir vaincu son gardien.¦Öffne das Reliquiar eines Tempels, nachdem du seinen Wächter besiegt hast.
advancement.aptitudes.life_vessel.title¦Coração pleno¦Cœur comblé¦Volles Herz
advancement.aptitudes.life_vessel.description¦Use um Vaso de vida.¦Utilisez un Vase de vie.¦Benutze ein Lebensgefäß.
advancement.aptitudes.bestiary_complete.title¦Cronista¦Chroniqueur¦Chronist
advancement.aptitudes.bestiary_complete.description¦Descubra todas as criaturas do bestiário.¦Découvrez toutes les créatures du bestiaire.¦Entdecke alle Kreaturen des Bestiariums.
advancement.aptitudes.synergist.title¦Sinergista¦Synergiste¦Synergetiker
advancement.aptitudes.synergist.description¦Ative as quatro sinergias (Y1, Y2, Y4 e Y5) em uma única sessão.¦Activez les quatre synergies (Y1, Y2, Y4 et Y5) en une seule session.¦Aktiviere alle vier Synergien (Y1, Y2, Y4 und Y5) in einer einzigen Sitzung.
advancement.aptitudes.eclipse_caller.title¦Quem chama a noite¦Celui qui appelle la nuit¦Wer die Nacht ruft
advancement.aptitudes.eclipse_caller.description¦Convoque um Eclipse com o Astrolábio do Crepúsculo ou Damnorath.¦Invoquez une Éclipse avec l'Astrolabe du Crépuscule ou Damnorath.¦Beschwöre eine Sonnenfinsternis mit dem Astrolabium der Abenddämmerung oder dem Damnorath.
synergy.aptitudes.disabled¦As sinergias estão desativadas neste servidor.¦Les synergies sont désactivées sur ce serveur.¦Synergien sind auf diesem Server deaktiviert.
synergy.aptitudes.status¦Sinergias ativadas nesta sessão: %s/%s¦Synergies activées durant cette session : %s/%s¦In dieser Sitzung aktivierte Synergien: %s/%s
synergy.aptitudes.line¦%s · %s: %s¦%s · %s : %s¦%s · %s: %s
synergy.aptitudes.name.1¦Trilha ↔ Habilidades¦Voie ↔ Capacités¦Pfad ↔ Fähigkeiten
synergy.aptitudes.name.2¦Ressonância de grupo¦Résonance de groupe¦Gruppenresonanz
synergy.aptitudes.name.4¦Armadura ↔ Trilha¦Armure ↔ Voie¦Rüstung ↔ Pfad
synergy.aptitudes.name.5¦Combos ↔ Pedras angulares¦Combos ↔ Clés de voûte¦Kombos ↔ Schlusssteine
synergy.aptitudes.seen¦ativa¦active¦aktiv
synergy.aptitudes.unseen¦ainda não¦pas encore¦noch nicht
synergy.aptitudes.tip.radius¦Sinergia de trilha: +%s%% de raio¦Synergie de voie : +%s%% de rayon¦Pfadsynergie: +%s%% Radius
synergy.aptitudes.tip.reach¦Sinergia de trilha: +%s%% de alcance¦Synergie de voie : +%s%% de portée¦Pfadsynergie: +%s%% Reichweite
synergy.aptitudes.tip.impulse¦Sinergia de trilha: +%s%% de impulso¦Synergie de voie : +%s%% d'élan¦Pfadsynergie: +%s%% Schwung
synergy.aptitudes.tip.damage¦Sinergia de trilha: +%s%% de dano¦Synergie de voie : +%s%% de dégâts¦Pfadsynergie: +%s%% Schaden
synergy.aptitudes.tip.energy¦Sinergia de trilha: -%s%% de custo de mana¦Synergie de voie : -%s%% de coût en mana¦Pfadsynergie: -%s%% Manakosten
""")

# v63 (C4): jefes animados (GeckoLib).
add('', """
entity.aptitudes.faceless_colossus¦O Colosso Sem Rosto¦Le Colosse sans visage¦Der gesichtslose Koloss
entity.aptitudes.osario_quebrado¦Ossuário Quebrado¦Ossuaire brisé¦Zerbrochenes Beinhaus
item.aptitudes.osario_quebrado_spawn_egg¦Ovo de aparição do Osario Quebrado¦Œuf d'apparition de l'Ossuaire brisé¦Erscheinungsei des Zerbrochenen Beinhauses
bestiary.aptitudes.osario_quebrado.tip¦O Ossuário avisa antes de atacar. Esquive para o lado quando ele investir e recue quando erguer a carga.¦L’Ossuaire donne un signe avant de frapper. Esquivez de côté quand il charge et reculez quand il soulève sa charge.¦Das Beinhaus kündigt seine Schläge an. Weiche seitlich aus, wenn es anstürmt, und geh auf Abstand, wenn es seine Last hebt.
contract.aptitudes.kind.nether¦Caça no Nether¦Chasse au Nether¦Jagd im Nether
contract.aptitudes.kind.new_mob¦Criaturas novas¦Créatures nouvelles¦Neue Kreaturen
contract.aptitudes.kind.expedition¦Expedição¦Expédition¦Expedition
entity.aptitudes.escorificador_hierro¦Escorificador de Ferro¦Scorificateur de fer¦Eisenschlacker
item.aptitudes.escorificador_hierro_spawn_egg¦Ovo de aparição do Escorificador de Ferro¦Œuf d'apparition du Scorificateur de fer¦Erscheinungsei des Eisenschlackers
bestiary.aptitudes.escorificador_hierro.tip¦Ferro e rocha com uma grelha incandescente no peito. A grelha acende antes de um golpe esmagador: saia do caminho.¦Fer et roche avec une grille incandescente sur la poitrine. La grille s'allume juste avant un coup écrasant : écartez-vous.¦Eisen und Gestein mit einem glühenden Gitter auf der Brust. Das Gitter leuchtet kurz vor einem zermalmenden Schlag auf: Weich aus.
boss.aptitudes.ruins_blocked¦As ruínas não podem ser fechadas: o terreno ao redor da invocação está ocupado.¦Les ruines ne peuvent pas être scellées : le terrain autour de l'invocation est encombré.¦Die Ruinen können nicht versiegelt werden: Der Boden um die Beschwörung ist blockiert.
elite.aptitudes.thorny¦Espinhoso¦Épineux¦Dornig
elite.aptitudes.searing¦Abrasador¦Brûlant¦Versengend
expedition.aptitudes.modifier.fog¦Névoa¦Brouillard¦Nebel
expedition.aptitudes.modifier.ember_rain¦Chuva de brasas¦Pluie de braises¦Glutregen
expedition.aptitudes.modifier.elite_surge¦Onda de elites¦Déferlante d'élites¦Elitenwelle
expedition.aptitudes.modifier.hunger¦Fome¦Faim¦Hunger
expedition.aptitudes.modifier.boss_stagger¦Chefe atordoado¦Boss étourdi¦Boss betäubt
expedition.aptitudes.modifier.loot_boost¦Saque abundante¦Butin abondant¦Reiche Beute
expedition.aptitudes.modifiers¦Modificadores: %s¦Modificateurs : %s¦Modifikatoren: %s
item.aptitudes.expedition_token¦Ficha de expedição¦Jeton d'expédition¦Expeditionsmarke
expedition.aptitudes.started¦Expedição iniciada com %s módulos. Primeiro: %s.¦Expédition lancée avec %s modules. Premier : %s.¦Expedition mit %s Modulen gestartet. Erstes: %s.
expedition.aptitudes.module_next¦Módulo %s/%s: %s.¦Module %s/%s : %s.¦Modul %s/%s: %s.
expedition.aptitudes.complete¦Expedição concluída: %s esmeraldas e %s fragmentos de alma.¦Expédition terminée : %s émeraudes et %s fragments d'âme.¦Expedition abgeschlossen: %s Smaragde und %s Seelensplitter.
expedition.aptitudes.timeout¦A expedição expirou.¦L'expédition a expiré.¦Die Expedition ist abgelaufen.
expedition.aptitudes.already¦Você já tem uma expedição em andamento.¦Vous avez déjà une expédition en cours.¦Du hast bereits eine laufende Expedition.
expedition.aptitudes.overworld_only¦As expedições só começam no Overworld.¦Les expéditions ne peuvent commencer que dans le monde principal.¦Expeditionen können nur in der Oberwelt beginnen.
expedition.aptitudes.module.combat¦Combate¦Combat¦Kampf
expedition.aptitudes.module.puzzle¦Coleta de almas¦Collecte d'âmes¦Seelensammlung
expedition.aptitudes.module.elite¦Elite¦Élite¦Elite
expedition.aptitudes.module.event¦Evento¦Événement¦Ereignis
expedition.aptitudes.module.boss¦Chefe¦Boss¦Boss
item.aptitudes.automaton_orb¦Esfera do Autômato¦Orbe de l'Automate¦Kugel des Automaten
item.aptitudes.automaton_orb_deflected¦Esfera devolvida do Autômato¦Orbe de l'Automate renvoyé¦Zurückgeworfene Kugel des Automaten
entity.aptitudes.errante_velado¦Andarilho Velado¦Errant voilé¦Verschleierter Wanderer
item.aptitudes.errante_velado_spawn_egg¦Ovo de aparição do Andarilho Velado¦Œuf d'apparition de l'Errant voilé¦Erscheinungsei des Verschleierten Wanderers
bestiary.aptitudes.errante_velado.tip¦Um véu de névoa de almas que flutua até os vivos. Fica suspenso e depois rasga com seu braço longo e com garra.¦Un voile de brume d'âmes qui dérive vers les vivants. Il reste suspendu puis déchire avec son long bras griffu.¦Ein Schleier aus Seelennebel, der auf die Lebenden zutreibt. Er schwebt und reißt dann mit seinem langen, krallenbewehrten Arm zu.
item.aptitudes.jiron_velo_espectral¦Farrapo de Véu Espectral¦Lambeau de voile spectral¦Spektraler Schleierfetzen
item.aptitudes.nucleo_osario¦Núcleo do Ossuário¦Noyau de l'ossuaire¦Ossuariumskern
item.aptitudes.ancla_del_velo¦Âncora do Véu¦Ancre du voile¦Schleieranker
item.aptitudes.ancla_del_velo.tooltip¦Forjada com restos do Véu. Alguma porta selada a espera.¦Forgée avec des restes du voile. Une porte scellée l'attend.¦Aus Resten des Schleiers geschmiedet. Eine versiegelte Tür wartet darauf.
subtitles.aptitudes.errante_ambient¦O Errante Velado sussurra¦Le Vagabond voilé murmure¦Verhüllter Wanderer flüstert
subtitles.aptitudes.errante_alert¦O Errante Velado fica alerta¦Le Vagabond voilé se met en alerte¦Verhüllter Wanderer wird aufmerksam
subtitles.aptitudes.errante_prepare¦O véu do Errante se estica¦Le voile du Vagabond se tend¦Schleier des Wanderers spannt sich
subtitles.aptitudes.errante_rend¦O Errante rasga o ar¦Le Vagabond lacère¦Verhüllter Wanderer schlägt
subtitles.aptitudes.errante_hurt¦O Errante Velado sofre dano¦Le Vagabond voilé est blessé¦Verhüllter Wanderer wird verletzt
subtitles.aptitudes.errante_death¦O Errante Velado desaba¦Le Vagabond voilé s’effondre¦Verhüllter Wanderer bricht zusammen
subtitles.aptitudes.errante_despawn¦O Errante Velado se dissipa¦Le Vagabond voilé se dissipe¦Verhüllter Wanderer verblasst
subtitles.aptitudes.osario.ambient¦O Ossuário Quebrado chocalha¦L’Ossuaire brisé cliquette¦Zerbrochenes Beinhaus klappert
subtitles.aptitudes.osario.alert¦O Ossuário Quebrado rosna¦L’Ossuaire brisé gronde¦Zerbrochenes Beinhaus knurrt
subtitles.aptitudes.osario.hurt¦Os ossos do Ossuário estalam¦Les os de l’Ossuaire craquent¦Knochen des Beinhauses knacken
subtitles.aptitudes.osario.death¦O Ossuário Quebrado desmorona¦L’Ossuaire brisé s’effondre¦Zerbrochenes Beinhaus stürzt ein
subtitles.aptitudes.osario.claw¦O Ossuário prepara um arranhão¦L’Ossuaire prépare un coup de griffe¦Beinhaus holt zum Krallenhieb aus
subtitles.aptitudes.osario.heavy¦O Ossuário prepara um golpe amplo¦L’Ossuaire prépare un grand balayage¦Beinhaus holt zum Rundumschlag aus
subtitles.aptitudes.osario.slam_charge¦O Ossuário ergue sua carga¦L’Ossuaire soulève sa charge¦Beinhaus hebt seine Last
subtitles.aptitudes.osario.slam_hit¦A carga do Ossuário atinge o chão¦La charge de l’Ossuaire heurte le sol¦Die Last des Beinhauses kracht auf den Boden
subtitles.aptitudes.osario.lunge¦O Ossuário se prepara para investir¦L’Ossuaire se prépare à charger¦Beinhaus setzt zum Ansturm an
subtitles.aptitudes.osario.step¦O Ossuário arrasta sua carga¦L’Ossuaire traîne sa charge¦Beinhaus schleift seine Last
subtitles.aptitudes.berserker_roar¦O Berserker ruge¦Le Berserker rugit¦Berserker brüllt
subtitles.aptitudes.berserker_war_cry¦Grito de guerra¦Cri de guerre¦Kriegsschrei
subtitles.aptitudes.berserker_slam¦O chão se despedaça¦Le sol se fissure¦Der Boden zerbirst
subtitles.aptitudes.berserker_whoosh¦Uma lâmina assobia¦Une lame siffle¦Eine Klinge zischt
subtitles.aptitudes.berserker_heartbeat¦A fúria pulsa¦La fureur bat¦Die Wut pocht
subtitles.aptitudes.berserker_leap¦O Berserker salta¦Le Berserker bondit¦Berserker springt
subtitles.aptitudes.mage_charge¦A magia se concentra¦La magie se concentre¦Magie sammelt sich
subtitles.aptitudes.mage_bolt¦Um raio arcano crepita¦Un éclair arcanique crépite¦Ein Arkanblitz knistert
subtitles.aptitudes.mage_blink¦O mago pisca¦Le mage se téléporte¦Der Magier blinzelt
subtitles.aptitudes.mage_time¦O tempo desacelera¦Le temps ralentit¦Die Zeit verlangsamt sich
subtitles.aptitudes.mage_missile¦Um míssil arcano assobia¦Un missile arcanique siffle¦Ein Arkangeschoss pfeift
subtitles.aptitudes.mage_impact¦Um cristal estoura¦Un cristal éclate¦Ein Kristall zerspringt
subtitles.aptitudes.assassin_vanish¦Uma bomba de fumaça explode¦Une bombe fumigène éclate¦Eine Rauchbombe platzt
subtitles.aptitudes.assassin_slash¦Uma lâmina corta o ar¦Une lame fend l'air¦Eine Klinge zischt
subtitles.aptitudes.assassin_step¦Alguém atravessa as sombras¦Quelqu'un traverse les ombres¦Jemand tritt durch die Schatten
subtitles.aptitudes.assassin_throw¦Facas giram¦Des couteaux tournoient¦Messer wirbeln
subtitles.aptitudes.assassin_impact¦Uma lâmina se crava¦Une lame se plante¦Eine Klinge schlägt ein
subtitles.aptitudes.herbalist_balm¦Um bálsamo curativo floresce¦Un baume apaisant éclot¦Ein heilender Balsam erblüht
subtitles.aptitudes.herbalist_rain¦Cai uma chuva curativa¦Une pluie guérisseuse tombe¦Heilender Regen fällt
subtitles.aptitudes.herbalist_spore¦Esporos explodem¦Des spores éclatent¦Sporen platzen
subtitles.aptitudes.engineer_grapple¦Um gancho é disparado¦Un grappin est tiré¦Ein Enterhaken schießt
subtitles.aptitudes.engineer_throw¦Uma granada é lançada¦Une grenade est lancée¦Eine Granate fliegt
subtitles.aptitudes.engineer_blast¦Uma explosão de pulso¦Une explosion pulsée¦Ein Pulsknall
subtitles.aptitudes.lancer_leap¦Um dragão salta¦Un dragon bondit¦Ein Drache springt
subtitles.aptitudes.lancer_thrust¦Uma lança perfura¦Une lance transperce¦Ein Speer stößt zu
subtitles.aptitudes.lancer_slam¦O dragão aterrissa¦Le dragon atterrit¦Der Drache landet
subtitles.aptitudes.swordsman_draw¦Uma lâmina é sacada¦Une lame est dégainée¦Eine Klinge wird gezogen
subtitles.aptitudes.swordsman_cut¦Uma lâmina corta¦Une lame tranche¦Eine Klinge schneidet
subtitles.aptitudes.paladin_consecrate¦O chão é consagrado¦Le sol est consacré¦Der Boden wird geweiht
subtitles.aptitudes.paladin_hammer¦Um martelo sagrado golpeia¦Un marteau sacré frappe¦Ein heiliger Hammer schlägt zu
subtitles.aptitudes.necromancer_spear¦Uma lança de osso voa¦Une lance d'os file¦Ein Knochenspeer fliegt
subtitles.aptitudes.necromancer_siphon¦Almas são drenadas¦Des âmes sont drainées¦Seelen werden entzogen
subtitles.aptitudes.druid_howl¦Uma matilha uiva¦Une meute hurle¦Ein Rudel heult
subtitles.aptitudes.druid_thorns¦Espinhos chicoteiam¦Des épines fouettent¦Dornen peitschen
subtitles.aptitudes.merchant_coin¦Uma moeda zune¦Une pièce siffle¦Eine Münze zischt
subtitles.aptitudes.merchant_guard¦Sinos dourados soam¦Des clochettes dorées tintent¦Goldene Glocken klingen
subtitles.aptitudes.monk_kick¦Um chute voador acerta¦Un coup de pied volant frappe¦Ein Flugtritt trifft
subtitles.aptitudes.monk_fist¦Um punho acerta¦Un poing frappe¦Eine Faust schlägt zu
subtitles.aptitudes.gunslinger_shot¦Um tiro arcano estala¦Un tir arcanique claque¦Ein arkaner Schuss kracht
subtitles.aptitudes.gunslinger_mark¦Um alvo é marcado¦Une cible est marquée¦Ein Ziel wird markiert
subtitles.aptitudes.weapon_greatsword¦Uma espada espectral golpeia¦Une épée spectrale s'abat¦Ein Geisterschwert schwingt
subtitles.aptitudes.weapon_prison¦Lâminas se fecham¦Des lames se referment¦Klingen schließen sich
subtitles.aptitudes.shapeshifter_pounce¦Uma fera salta¦Une bête bondit¦Eine Bestie springt
subtitles.aptitudes.shapeshifter_howl¦Uma fera uiva¦Une bête hurle¦Eine Bestie heult
subtitles.aptitudes.hunter_shot¦Uma flecha assobia¦Une flèche siffle¦Ein Pfeil pfeift
subtitles.aptitudes.hunter_trap¦Uma armadilha se fecha¦Un piège claque¦Eine Falle schnappt zu
subtitles.aptitudes.hunter_falcon¦Um falcão grita¦Un faucon crie¦Ein Falke kreischt
subtitles.aptitudes.bard_song¦Uma canção ecoa¦Une chanson retentit¦Ein Lied erklingt
subtitles.aptitudes.bard_dissonance¦Uma dissonância ecoa¦Une dissonance éclate¦Ein Misston dröhnt
subtitles.aptitudes.warlock_curse¦Uma maldição sussurra¦Une malédiction murmure¦Ein Fluch flüstert
subtitles.aptitudes.warlock_bolt¦Um raio abissal estala¦Un éclair abyssal claque¦Ein Abgrundblitz kracht
subtitles.aptitudes.warlock_imps¦Diabretes gargalham¦Des diablotins ricanent¦Wichtel kichern
subtitles.aptitudes.warlock_doom¦A perdição soa¦Le glas sonne¦Das Verhängnis läutet
subtitles.aptitudes.tamer_command¦A matilha recebe uma ordem¦La meute reçoit un ordre¦Das Rudel erhält einen Befehl
subtitles.aptitudes.tamer_stampede¦Uma debandada avança¦Une ruée charge¦Eine Stampede stürmt
subtitles.aptitudes.element_fire¦Chamas rugem¦Les flammes rugissent¦Flammen brüllen
subtitles.aptitudes.element_ice¦O gelo se estilhaça¦La glace éclate¦Eis zerspringt
subtitles.aptitudes.element_lightning¦Um raio estala¦La foudre claque¦Ein Blitz kracht
subtitles.aptitudes.element_earth¦A terra ribomba¦La terre gronde¦Die Erde grollt
subtitles.aptitudes.element_wind¦Uma rajada sopra¦Une rafale souffle¦Eine Böe weht
subtitles.aptitudes.element_water¦A água respinga¦L'eau éclabousse¦Wasser spritzt
subtitles.aptitudes.element_magic¦Sinos brilhantes soam¦Des carillons brillants tintent¦Helle Glocken klingen
subtitles.aptitudes.element_dark¦A escuridão pulsa¦L'obscurité palpite¦Die Dunkelheit pulsiert
subtitles.aptitudes.feedback_heavy¦Um golpe pesado acerta¦Un coup lourd frappe¦Ein schwerer Schlag trifft
subtitles.aptitudes.feedback_crit¦Um golpe crítico¦Un coup critique¦Ein kritischer Treffer
subtitles.aptitudes.feedback_block¦Um golpe é bloqueado¦Un coup est paré¦Ein Schlag wird geblockt
subtitles.aptitudes.feedback_heal¦A cura faz efeito¦Un soin fait effet¦Eine Heilung wirkt
subtitles.aptitudes.feedback_denied¦Falta energia¦Pas assez d'énergie¦Nicht genug Energie
subtitles.aptitudes.parry_perfect¦Aparo perfeito¦Parade parfaite¦Perfekte Parade
subtitles.aptitudes.parry_riposte¦Golpe de misericórdia¦Coup de grâce¦Gnadenstoß
subtitles.aptitudes.charge_ready¦Uma arma se carrega¦Une arme se charge¦Eine Waffe lädt sich auf
subtitles.aptitudes.charged_strike¦Um golpe carregado acerta¦Un coup chargé frappe¦Ein aufgeladener Schlag trifft
subtitles.aptitudes.grand_berserker¦O rugido de um berserker sacode o ar¦Le rugissement d'un berserker secoue l'air¦Das Brüllen eines Berserkers erschüttert die Luft
subtitles.aptitudes.grand_elementalist¦Os elementos convergem¦Les éléments convergent¦Die Elemente vereinen sich
subtitles.aptitudes.grand_shapeshifter¦Carne e osso se transformam¦La chair et l'os changent¦Fleisch und Knochen wandeln sich
subtitles.aptitudes.grand_paladin¦Um sino sagrado toca¦Une cloche sacrée sonne¦Eine heilige Glocke läutet
subtitles.aptitudes.grand_engineer¦A maquinaria ruge¦La machinerie rugit¦Die Maschinerie dröhnt
subtitles.aptitudes.grand_rumble¦O chão ribomba¦Le sol gronde¦Der Boden grollt
subtitles.aptitudes.grand_mage¦Um poder arcano irrompe¦Un pouvoir arcanique se déchaîne¦Arkane Macht entlädt sich
subtitles.aptitudes.grand_assassin¦Uma sombra ataca¦Une ombre frappe¦Ein Schatten schlägt zu
subtitles.aptitudes.grand_herbalist¦A vida floresce¦La vie éclot¦Leben erblüht
subtitles.aptitudes.grand_lancer¦Uma estocada brutal acerta¦Une estocade puissante frappe¦Ein mächtiger Stoß trifft
subtitles.aptitudes.grand_swordsman¦Uma lâmina canta¦Une lame chante¦Eine Klinge singt
subtitles.aptitudes.grand_necromancer¦Os mortos se agitam¦Les morts s'agitent¦Die Toten regen sich
subtitles.aptitudes.grand_druid¦A natureza responde¦La nature répond¦Die Natur antwortet
subtitles.aptitudes.grand_merchant¦Moedas tilintam¦Des pièces tintent¦Münzen klingeln
subtitles.aptitudes.grand_monk¦Um gongo ressoa¦Un gong résonne¦Ein Gong dröhnt
subtitles.aptitudes.grand_gunslinger¦Um tiro estala¦Un coup de feu claque¦Ein Schuss knallt
subtitles.aptitudes.grand_weapon_summoner¦Lâminas espectrais ressoam¦Des lames spectrales résonnent¦Geisterklingen klirren
subtitles.aptitudes.evolved_nova¦Uma onda de choque explode¦Une onde de choc éclate¦Eine Druckwelle bricht los
subtitles.aptitudes.evolved_beam¦Um raio de poder dispara¦Un rayon de puissance jaillit¦Ein Energiestrahl schießt
subtitles.aptitudes.evolved_cone¦Uma varredura violenta¦Un balayage violent¦Ein weiter Hieb
subtitles.aptitudes.evolved_dash¦Uma investida arrasa¦Une charge déferle¦Ein Ansturm rast vorbei
subtitles.aptitudes.evolved_zone¦O poder chove¦La puissance s'abat¦Macht regnet herab
subtitles.aptitudes.evolved_vortex¦Um vórtice atrai¦Un vortex attire¦Ein Wirbel zieht an
subtitles.aptitudes.evolved_aura¦Uma aura cresce¦Une aura s'étend¦Eine Aura schwillt an
subtitles.aptitudes.evolved_heal¦Sinos suaves curam feridas¦Des clochettes soignent les blessures¦Sanfte Glocken heilen Wunden
subtitles.aptitudes.evolved_shield¦Uma proteção se ergue¦Une protection se dresse¦Ein Schutz erscheint
subtitles.aptitudes.evolved_summon¦Aliados atendem ao chamado¦Des alliés répondent à l'appel¦Verbündete folgen dem Ruf
subtitles.aptitudes.grand_hunter¦Um falcão grita¦Un faucon crie¦Ein Falke schreit
subtitles.aptitudes.grand_bard¦Um acorde soa¦Un accord retentit¦Ein Akkord erklingt
subtitles.aptitudes.grand_warlock¦Um zumbido sombrio cresce¦Un bourdonnement sombre enfle¦Ein dunkles Dröhnen schwillt an
subtitles.aptitudes.grand_tamer¦Uma trompa chama a matilha¦Un cor appelle la meute¦Ein Horn ruft das Rudel
entity.aptitudes.custodio_cuatro_llaves¦O Custódio das Quatro Chaves¦Le Gardien des Quatre Clés¦Der Wächter der vier Schlüssel
item.aptitudes.faceless_colossus_spawn_egg¦Ovo gerador do Colosso Sem Rosto¦Œuf d'apparition du Colosse sans visage¦Spawn-Ei des gesichtslosen Kolosses
bestiary.aptitudes.faceless_colossus.tip¦Guerreiro gigante com espadão. Anuncia um golpe amplo e um golpe descendente com onda: saia do círculo marcado. Com metade da vida sua armadura racha: fica mais rápido, investe de longe e recebe mais dano.¦Guerrier géant armé d'une grande épée. Il annonce un large balayage et un coup plongeant avec onde de choc : sortez du cercle marqué. À mi-vie son armure se fissure : il va plus vite, charge de loin et subit plus de dégâts.¦Riesiger Krieger mit Zweihänder. Er kündigt einen weiten Hieb und einen Abwärtsschlag mit Schockwelle an: Verlasse den markierten Kreis. Bei halber Lebenskraft bricht seine Rüstung: Er wird schneller, stürmt aus der Ferne an und erleidet mehr Schaden.
event.aptitudes.soul_fog.boss¦O chão se racha. Algo enorme se ergue da Névoa das Almas…¦Le sol se fend. Quelque chose d’énorme surgit de la Brume des âmes…¦Der Boden reißt auf. Etwas Gewaltiges erhebt sich aus dem Seelennebel…
event.aptitudes.soul_fog.hud¦%s · %s¦%s · %s¦%s · %s
event.aptitudes.soul_fog.stage.mist.name¦Bruma¦Brume légère¦Dunst
event.aptitudes.soul_fog.stage.veil.name¦Véu¦Voile¦Schleier
event.aptitudes.soul_fog.stage.tide.name¦Maré¦Marée¦Flut
event.aptitudes.soul_fog.stage.call.name¦Chamado¦Appel¦Ruf
event.aptitudes.soul_fog.stage.ebb.name¦Refluxo¦Reflux¦Ebbe
event.aptitudes.soul_fog.stage.veil.notice¦A névoa se adensa em um véu. O horizonte desaparece.¦La brume s’épaissit en un voile. L’horizon disparaît.¦Der Nebel verdichtet sich zu einem Schleier. Der Horizont verschwindet.
event.aptitudes.soul_fog.stage.tide.notice¦A maré de almas sobe. Os sussurros vêm de todos os lados.¦La marée des âmes monte. Les murmures viennent de toutes parts.¦Die Flut der Seelen steigt. Das Flüstern kommt von überall.
event.aptitudes.soul_fog.stage.call.notice¦A névoa responde a um chamado vindo de baixo. É a sua hora mais escura.¦La brume répond à un appel venu d’en bas. C’est son heure la plus sombre.¦Der Nebel antwortet einem Ruf aus der Tiefe. Dies ist seine dunkelste Stunde.
event.aptitudes.soul_fog.stage.ebb.notice¦A névoa começa a recuar. As almas se afastam devagar.¦La brume commence à refluer. Les âmes s’éloignent lentement.¦Der Nebel beginnt zu weichen. Die Seelen ziehen sich langsam zurück.
boss.aptitudes.gran_osario_reward¦%s caiu! Você fica com o crânio.¦%s est tombé ! Vous prenez son crâne.¦%s ist gefallen! Du nimmst seinen Schädel an dich.
entity.aptitudes.gran_osario_quebrado¦Grande Ossuário Quebrado¦Grand Ossuaire brisé¦Großes Zerbrochenes Beinhaus
item.aptitudes.gran_osario_quebrado_spawn_egg¦Ovo de aparição do Grande Ossuário Quebrado¦Œuf d’apparition du Grand Ossuaire brisé¦Spawn-Ei des Großen Zerbrochenen Beinhauses
bestiary.aptitudes.gran_osario_quebrado.tip¦Um enorme ossuário que a Névoa das Almas ergue perto do fim. Seu arranhão, seu anel de névoa e seu açoite de almas são avisados antes de atingir. Ele chama Andarilhos Velados que o protegem: enquanto vivem, recebe muito menos dano, então mate-os primeiro. Na fase final, os absorve para se curar. Dissolve-se alguns minutos depois que a névoa termina.¦Un immense ossuaire que la Brume des âmes dresse vers sa fin. Son coup de griffes, son anneau de brume et son fouet d’âmes sont annoncés avant de frapper. Il appelle des Errants voilés qui le protègent : tant qu’ils vivent, il subit bien moins de dégâts, tuez-les d’abord. En phase finale, il les absorbe pour se soigner. Il se dissout quelques minutes après la fin de la brume.¦Ein riesiges Beinhaus, das der Seelennebel gegen sein Ende erhebt. Sein Prankenhieb, sein Nebelring und seine Seelenpeitsche werden vor dem Schlag angekündigt. Es ruft Verschleierte Wanderer, die es schützen: Solange sie leben, erleidet es weit weniger Schaden – tötet sie zuerst. In der letzten Phase absorbiert es sie, um sich zu heilen. Es löst sich wenige Minuten nach dem Ende des Nebels auf.
bestiary.aptitudes.gran_osario_quebrado.lore¦Tudo o que a névoa reúne acaba aqui: ossos, nomes e ecos que ninguém mais reclama.¦Tout ce que la brume rassemble finit ici : os, noms et échos que plus personne ne réclame.¦Alles, was der Nebel sammelt, endet hier: Knochen, Namen und Echos, die niemand mehr einfordert.
item.aptitudes.craneo_gran_osario¦Crânio do Grande Ossuário¦Crâne du Grand Ossuaire¦Schädel des Großen Beinhauses
item.aptitudes.craneo_gran_osario.tooltip¦Uma relíquia do maior ossuário da Névoa das Almas. Serve para fabricar a Chave do Véu.¦Une relique du plus grand ossuaire de la Brume des âmes. Elle sert à fabriquer la Clé du Voile.¦Eine Reliquie des größten Beinhauses des Seelennebels. Daraus wird der Schlüssel des Schleiers hergestellt.
item.aptitudes.llave_del_velo¦Chave do Véu¦Clé du Voile¦Schlüssel des Schleiers
item.aptitudes.llave_del_velo.tooltip¦Abre a escotilha da Cripta da Névoa, sob a câmara do Custódio. É consumida.¦Ouvre la trappe de la Crypte de la Brume, sous la chambre du Gardien. Elle est consommée.¦Öffnet die Luke der Nebelgruft unter der Kammer des Wächters. Er wird verbraucht.
item.aptitudes.training_dummy¦Boneco de treino¦Mannequin d'entraînement¦Übungspuppe
item.aptitudes.training_dummy.tooltip¦Mostra o dano que recebe. Bata nele agachado e com a mão vazia para recolhê-lo. Clique direito com a mão vazia para mudar a armadura.¦Affiche les dégâts reçus. Frappez-le accroupi, la main vide, pour le ramasser. Clic droit avec la main vide pour changer son armure.¦Zeigt den erlittenen Schaden. Schlage sie schleichend mit leerer Hand, um sie aufzuheben. Rechtsklick mit leerer Hand ändert die Rüstung.
entity.aptitudes.training_dummy¦Boneco de treino¦Mannequin d'entraînement¦Übungspuppe
aptitudes.dummy.reading¦Golpe %s · Total %s · DPS %s¦Coup %s · Total %s · DPS %s¦Treffer %s · Gesamt %s · DPS %s
aptitudes.dummy.armor¦Armadura do boneco: %s¦Armure du mannequin : %s¦Rüstung der Puppe: %s
block.aptitudes.crypt_hatch¦Escotilha da Cripta da Névoa¦Trappe de la Crypte de la Brume¦Luke der Nebelgruft
temple.aptitudes.crypt.opened¦A escotilha da Cripta da Névoa se abre.¦La trappe de la Crypte de la Brume s’ouvre.¦Die Luke der Nebelgruft öffnet sich.
temple.aptitudes.crypt.not_ready¦A escotilha está selada. Antes, derrote o Custódio.¦La trappe est scellée. Vainquez d’abord le Gardien.¦Die Luke ist versiegelt. Besiege zuerst den Wächter.
temple.aptitudes.crypt.needs_key¦Esta escotilha se abre com uma Chave do Véu.¦Cette trappe s’ouvre avec une Clé du Voile.¦Diese Luke öffnet sich mit einem Schlüssel des Schleiers.
temple.aptitudes.crypt.already_open¦A escotilha já está aberta.¦La trappe est déjà ouverte.¦Die Luke ist bereits offen.
temple.aptitudes.crypt.no_crypt¦Este templo não tem cripta.¦Ce temple n’a pas de crypte.¦Dieser Tempel hat keine Gruft.
temple.aptitudes.crypt.wave_1¦A névoa se agita: primeira onda!¦La brume s’agite : première vague !¦Der Nebel regt sich: erste Welle!
temple.aptitudes.crypt.wave_2¦Segunda onda!¦Deuxième vague !¦Zweite Welle!
temple.aptitudes.crypt.wave_3¦Terceira onda!¦Troisième vague !¦Dritte Welle!
temple.aptitudes.crypt.next_wave¦A onda terminou. A névoa se reúne de novo…¦La vague est terminée. La brume se rassemble à nouveau…¦Die Welle ist vorbei. Der Nebel sammelt sich erneut…
temple.aptitudes.crypt.climax¦A névoa se condensa em um campeão!¦La brume se condense en un champion !¦Der Nebel verdichtet sich zu einem Champion!
temple.aptitudes.crypt.done¦A névoa se dissipa. Um baú surge do chão.¦La brume se dissipe. Un coffre jaillit du sol.¦Der Nebel löst sich auf. Eine Truhe steigt aus dem Boden.
temple.aptitudes.crypt.champion¦Campeão da Cripta¦Champion de la Crypte¦Champion der Gruft
""")

# v63b-c (jefes): Guardián Desmontado y Autómata Antiguo.
add('', """
entity.aptitudes.dismantled_guardian¦Guardião Desmontado¦Gardien démantelé¦Zerlegter Wächter
entity.aptitudes.ancient_automaton¦Autômato Antigo¦Automate ancien¦Uralter Automat
entity.aptitudes.automaton_orb¦Esfera de energia¦Orbe d'énergie¦Energiekugel
item.aptitudes.dismantled_guardian_spawn_egg¦Ovo de aparição do Guardião Desmontado¦Œuf d'apparition du Gardien démantelé¦Spawn-Ei des zerlegten Wächters
item.aptitudes.ancient_automaton_spawn_egg¦Ovo de aparição do Autômato Antigo¦Œuf d'apparition de l'Automate ancien¦Spawn-Ei des uralten Automaten
piece.aptitudes.helm¦Elmo¦Heaume¦Helm
piece.aptitudes.shield¦Escudo¦Bouclier¦Schild
piece.aptitudes.gauntlets¦Manoplas¦Gantelets¦Handschuhe
guardian.aptitudes.piece_broken¦%s quebrado!¦%s brisé !¦%s zerbrochen!
guardian.aptitudes.core_exposed¦O núcleo está exposto!¦Le noyau est exposé !¦Der Kern liegt frei!
automaton.aptitudes.stunned¦Atordoado! Recebe o dobro de dano.¦Étourdi ! Il subit le double de dégâts.¦Betäubt! Doppelter Schaden.
bestiary.aptitudes.dismantled_guardian.tip¦Armadura vazia cujas peças devem ser quebradas em ordem: elmo, escudo e manoplas. Só a peça ativa recebe dano; quando as três caem, o núcleo fica exposto e recebe 50 % a mais. Seus ataques são anunciados antes de atingir.¦Armure vide dont les pièces doivent être brisées dans l'ordre : heaume, bouclier, gantelets. Seule la pièce active subit des dégâts ; quand les trois tombent, le noyau est exposé et subit 50 % de dégâts en plus. Ses attaques sont annoncées.¦Leere Rüstung, deren Teile in der Reihenfolge Helm, Schild, Handschuhe zerbrochen werden müssen. Nur das aktive Teil nimmt Schaden; sind alle drei gefallen, liegt der Kern frei und erleidet 50 % mehr Schaden. Angriffe werden vorher angekündigt.
bestiary.aptitudes.ancient_automaton.tip¦Construto de pedra e bronze. Suas esferas de energia podem ser rebatidas: a que o atinge o atordoa por 5 s, e enquanto estiver atordoado recebe o dobro de dano. Na fase 2 dispara um raio que para nos blocos sólidos. Não pode ser empurrado.¦Construct de pierre et de bronze. Ses orbes d'énergie peuvent être renvoyées : celle qui l'atteint l'étourdit 5 s, et pendant ce temps il subit le double de dégâts. En phase deux, il tire un rayon arrêté par les blocs solides. Il ne peut pas être repoussé.¦Konstrukt aus Stein und Bronze. Seine Energiekugeln können zurückgeschlagen werden: Die Kugel, die ihn trifft, betäubt ihn für 5 s, und während dieser Zeit erleidet er doppelten Schaden. In Phase zwei feuert er einen Strahl, der an festen Blöcken endet. Er lässt sich nicht wegstoßen.
""")

add('', """
aptitudes.respec.done¦Árvore de %s reiniciada: %s pontos devolvidos por %s níveis de experiência.¦Arbre de %s réinitialisé : %s points rendus pour %s niveaux d’expérience.¦Baum von %s zurückgesetzt: %s Punkte zurück für %s Erfahrungsstufen.
aptitudes.respec.disabled¦O reinício da árvore está desativado neste servidor.¦La réinitialisation de l’arbre est désactivée sur ce serveur.¦Das Zurücksetzen des Baums ist auf diesem Server deaktiviert.
aptitudes.respec.unavailable¦Você não pode reiniciar a árvore agora.¦Vous ne pouvez pas réinitialiser l’arbre pour le moment.¦Du kannst den Baum gerade nicht zurücksetzen.
aptitudes.respec.nothing_to_reset¦A árvore de %s não tem pontos gastos.¦L’arbre de %s n’a aucun point dépensé.¦Der Baum von %s hat keine ausgegebenen Punkte.
aptitudes.respec.not_enough_levels¦Você precisa de %2$s níveis de experiência para reiniciar a árvore de %1$s.¦Il vous faut %2$s niveaux d’expérience pour réinitialiser l’arbre de %1$s.¦Du brauchst %2$s Erfahrungsstufen, um den Baum von %1$s zurückzusetzen.
screen.aptitudes.respec.button¦Reiniciar¦Réinitialiser¦Zurücksetzen
screen.aptitudes.respec.confirm_title¦Reiniciar a árvore?¦Réinitialiser l’arbre ?¦Baum zurücksetzen?
screen.aptitudes.respec.confirm¦Reiniciar a árvore de %1$s devolve %2$s pontos e custa %3$s níveis de experiência. O nível e a evolução da classe não mudam, mas as sendas escolhidas ficam livres.¦Réinitialiser l’arbre de %1$s rend %2$s points et coûte %3$s niveaux d’expérience. Le niveau et l’évolution du rôle ne changent pas, mais les sentiers choisis redeviennent libres.¦Das Zurücksetzen des Baums von %1$s gibt %2$s Punkte zurück und kostet %3$s Erfahrungsstufen. Stufe und Entwicklung der Rolle bleiben, aber die gewählten Pfade werden frei.
screen.aptitudes.respec.cost¦Custa %s níveis de experiência¦Coûte %s niveaux d’expérience¦Kostet %s Erfahrungsstufen
screen.aptitudes.respec.missing¦Você precisa de %s níveis de experiência¦Il vous faut %s niveaux d’expérience¦Du brauchst %s Erfahrungsstufen
screen.aptitudes.respec.nothing¦Não há pontos gastos nesta classe¦Aucun point dépensé dans ce rôle¦Keine Punkte in dieser Rolle ausgegeben
""")

add('eclipse.aptitudes.', """
summon.disabled¦O Eclipse está desativado neste servidor.¦L’Éclipse est désactivée sur ce serveur.¦Die Sonnenfinsternis ist auf diesem Server deaktiviert.
""")

add('parry.aptitudes.', """
success¦Aparada!¦Parade !¦Parade!
finisher¦Golpe de misericórdia!¦Coup de grâce !¦Gnadenstoß!
late¦Aparada tardia!¦Parade tardive !¦Späte Parade!
""")

add('death.attack.aptitudes.', """
unblockable_strike¦%2$s esmagou %1$s através do escudo¦%2$s a écrasé %1$s à travers son bouclier¦%1$s wurde von %2$s durch den Schild zerschmettert
unblockable_strike.player¦%2$s esmagou %1$s através do escudo enquanto lutava contra %3$s¦%2$s a écrasé %1$s à travers son bouclier en combattant %3$s¦%1$s wurde im Kampf gegen %3$s von %2$s durch den Schild zerschmettert
""")

add('charge.aptitudes.', """
strike¦Golpe carregado!¦Coup chargé !¦Aufgeladener Schlag!
""")

add('message.aptitudes.', """
phrase.danger¦Perigo à frente¦Danger devant¦Gefahr voraus
phrase.treasure¦Tesouro à frente¦Trésor devant¦Schatz voraus
phrase.rest¦Bom lugar para descansar¦Bon endroit pour se reposer¦Guter Ort zum Rasten
phrase.hidden¦Caminho oculto¦Chemin caché¦Versteckter Weg
phrase.boss¦Chefe à frente¦Boss devant¦Boss voraus
phrase.ambush¦Cuidado com a emboscada¦Attention à l’embuscade¦Vorsicht, Hinterhalt
phrase.trap¦Armadilha!¦Piège !¦Falle!
phrase.look_up¦Tente olhar para cima¦Essayez de regarder en haut¦Schau mal nach oben
phrase.look_down¦Tente olhar para baixo¦Essayez de regarder en bas¦Schau mal nach unten
phrase.dead_end¦Beco sem saída¦Cul-de-sac¦Sackgasse
phrase.need_light¦Precisa de luz¦Il faut de la lumière¦Licht nötig
phrase.well_done¦Muito bem!¦Bien joué !¦Gut gemacht!
format¦%s  [+%s]¦%s  [+%s]¦%s  [+%s]
placed¦Mensagem deixada. Os outros podem lê-la e avaliá-la.¦Message laissé. Les autres peuvent le lire et l’évaluer.¦Nachricht hinterlassen. Andere können sie lesen und bewerten.
disabled¦As mensagens no chão estão desativadas neste servidor.¦Les messages au sol sont désactivés sur ce serveur.¦Bodennachrichten sind auf diesem Server deaktiviert.
bad_phrase¦Frase desconhecida. Use /aptitudes message list.¦Phrase inconnue. Utilisez /aptitudes message list.¦Unbekannte Phrase. Nutze /aptitudes message list.
limit¦Você já tem %s mensagens colocadas. Remova uma com /aptitudes message remove.¦Vous avez déjà %s messages posés. Retirez-en un avec /aptitudes message remove.¦Du hast bereits %s Nachrichten platziert. Entferne eine mit /aptitudes message remove.
cooldown¦Espere %s segundos antes de deixar outra mensagem.¦Attendez %s secondes avant de laisser un autre message.¦Warte %s Sekunden, bevor du eine weitere Nachricht hinterlässt.
failed¦Não foi possível colocar a mensagem.¦Le message n’a pas pu être posé.¦Die Nachricht konnte nicht platziert werden.
voted¦Avaliado: +%s¦Évalué : +%s¦Bewertet: +%s
own¦Você não pode avaliar sua própria mensagem.¦Vous ne pouvez pas évaluer votre propre message.¦Du kannst deine eigene Nachricht nicht bewerten.
already¦Você já avaliou esta mensagem.¦Vous avez déjà évalué ce message.¦Du hast diese Nachricht bereits bewertet.
removed¦Mensagem removida.¦Message retiré.¦Nachricht entfernt.
none_nearby¦Não há nenhuma mensagem sua a menos de 6 blocos.¦Aucun de vos messages à moins de 6 blocs.¦Keine deiner Nachrichten im Umkreis von 6 Blöcken.
list_header¦Frases disponíveis:¦Phrases disponibles :¦Verfügbare Phrasen:
""")

add('contract.aptitudes.', """
kind.soul_fog¦Convocar a Névoa das Almas¦Convoquer la Brume des âmes¦Seelennebel herbeirufen
kind.camp_clear¦Limpe um acampamento de¦Nettoyez un camp de¦Säubere ein Lager von
kind.trophy¦Entrega de sobra¦Livraison d'un surplus¦Abgabe von Überschuss
line_camp_clear¦[%s] Limpe um acampamento de %s ×%s¦[%s] Nettoyez un camp de %s ×%s¦[%s] Säubere ein Lager von %s ×%s
camp_type.hunter¦caçadores¦chasseurs¦Jägern
camp_type.warlock¦bruxos¦sorciers¦Hexern
camp_type.bandit¦bandidos¦bandits¦Banditen
camp_type.raided_merchant¦mercadores assaltados¦marchands pillés¦überfallenen Händlern
camp_type.deserter¦desertores¦déserteurs¦Deserteuren
camp_type.veil_cultist¦cultistas do Véu¦adeptes du Voile¦Schleierkultisten
camp_type.relic_seeker¦caçadores de relíquias¦chercheurs de reliques¦Reliquiensuchern
fog_disabled¦A Névoa das Almas está desativada neste servidor.¦La Brume des âmes est désactivée sur ce serveur.¦Der Seelennebel ist auf diesem Server deaktiviert.
""")

add('aptitudes.structure.', """
three_towers¦As Três Torres Senhoriais¦Les Trois Tours Seigneuriales¦Die Drei Herrenturme
""")

add('', """
block.aptitudes.three_towers_controller¦Pedra da Vigília¦Pierre de la Veille¦Stein der Wacht
towers.aptitudes.guardian_woke¦Um cavaleiro oco se ergue de seu posto…¦Un chevalier creux se lève de son poste…¦Ein hohler Ritter erhebt sich von seinem Posten…
towers.aptitudes.guardian_down¦Um guardião caiu. Restam %s.¦Un gardien est tombé. Il en reste %s.¦Ein Wächter ist gefallen. Noch %s übrig.
towers.aptitudes.lord_open¦A porta selada da torre do Marechal cede.¦La porte scellée de la tour du Maréchal cède.¦Die versiegelte Tür des Marschallturms gibt nach.
towers.aptitudes.marshal_ready¦Os dois Guardiões caíram. O Marechal já pode ser enfrentado.¦Les deux Gardiens sont tombés. Vous pouvez désormais affronter le Maréchal.¦Beide Wächter sind gefallen. Der Marschall kann nun herausgefordert werden.
towers.aptitudes.colossus_woke¦O Marechal sem rosto desperta.¦Le Maréchal sans visage s’éveille.¦Der gesichtslose Marschall erwacht.
towers.aptitudes.colossus_down¦A Vigília terminou.¦La Veille est terminée.¦Die Wacht ist vorbei.
advancement.aptitudes.three_towers.title¦Fim da Vigília¦Fin de la Veille¦Das Ende der Wacht
advancement.aptitudes.three_towers.description¦Derrote o Colosso Sem Rosto nas Três Torres Senhoriais.¦Vainquez le Colosse sans visage dans les Trois Tours Seigneuriales.¦Besiege den gesichtslosen Koloss in den Drei Herrenturmen.
""")
