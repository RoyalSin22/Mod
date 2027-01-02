"""Traducción inicial del grimorio (T8 fase 2), pendiente de revisión nativa.

Las recetas se consultan en el juego. El bloque de filas de evolución procede
de su generador para que no se duplique como texto mantenido a mano.
"""
from check_lang import LOCALES
from gen_evolved_lang import guide_extra

TRANSLATIONS = {locale: {} for locale in LOCALES}


def chapter(name, titles, bodies):
    for locale, title, body in zip(LOCALES, titles, bodies, strict=True):
        prefix = f'guide.aptitudes.{name}'
        if prefix + '.title' in TRANSLATIONS[locale]:
            raise ValueError(f'Capítulo duplicado: {name}')
        TRANSLATIONS[locale][prefix + '.title'] = title
        TRANSLATIONS[locale][prefix + '.body'] = body.strip()


chapter('start', ('Boas-vindas', 'Bienvenue', 'Willkommen'), (
    """Aptitudes é um sistema RPG completo: suas HABILIDADES evoluem com as ações (minerar, cortar madeira, lutar…), seus ATRIBUTOS são comprados em uma Fogueira com experiência, e você escolhe uma CLASSE principal e uma secundária, cada uma com árvore de talentos, mana e habilidades.

Primeiros passos:
1. Faça uma Fogueira na Mesa da Guilda e descanse.
2. Pressione J e escolha a classe principal.
3. Gaste pontos na árvore (J) e equipe suas ativas.
4. Use V, B (classe principal) e N, M (secundária).""",
    """Aptitudes est un système RPG complet : vos COMPÉTENCES progressent par vos actions (miner, couper du bois, combattre…), vos ATTRIBUTS s'achètent à un feu de camp avec de l'expérience, et vous choisissez un RÔLE principal et un secondaire, chacun avec son arbre de talents, son mana et ses capacités.

Premiers pas :
1. Fabriquez un feu de camp à la Table de guilde et reposez-vous.
2. Appuyez sur J et choisissez votre rôle principal.
3. Dépensez vos points d'arbre (J) et équipez vos capacités actives.
4. Utilisez V, B (rôle principal) et N, M (secondaire).""",
    """Aptitudes ist ein vollständiges RPG-System: Deine FERTIGKEITEN steigen durch Tätigkeiten (Bergbau, Holzfällen, Kämpfen…), deine ATTRIBUTE kaufst du mit Erfahrung an einem Leuchtfeuer. Du wählst eine HAUPTROLLE und eine NEBENROLLE, jede mit eigenem Talentbaum, Mana und Fähigkeiten.

Erste Schritte:
1. Baue ein Leuchtfeuer am Gildentisch und raste dort.
2. Drücke J und wähle deine Hauptrolle.
3. Verteile Baumpunkte (J) und rüste aktive Fähigkeiten aus.
4. Nutze V, B (Hauptrolle) und N, M (Nebenrolle)."""))

chapter('keys', ('Teclas', 'Touches', 'Tasten'), (
    """K: atributos e habilidades.
J: classes e árvore de talentos.
V / B: ativas da classe principal.
N / M: ativas da classe secundária.
Z: habilidade característica (Mestre).
R: definitiva (estágio Definitivo).
H: habilidade lendária.
G: trocar elemento (Xamã); segure para a roda.
Y: acessórios.
O: alternar HUD; Shift + O: ajustes do HUD.
Na árvore: arraste para mover, roda para zoom, C para centralizar. Se a janela não couber (escala de interface grande), use a roda fora da árvore ou PgUp/PgDn para rolar.
No grimório: ↑/↓ mudam o capítulo; clique em um item para ver sua receita; Backspace ou botão lateral do mouse voltam; ←/→ alternam a receita.
U (em um inventário, sobre um item do Aptitudes): abre sua página no grimório. Abas no topo: Bestiário, Progresso, Busca e Marcadores (☆ em qualquer página).
Tudo pode ser alterado em Opções → Controles.""",
    """K : attributs et compétences.
J : rôles et arbre de talents.
V / B : capacités actives du rôle principal.
N / M : capacités actives du rôle secondaire.
Z : capacité signature (Maître).
R : ultime (stade Ultime).
H : capacité légendaire.
G : changer d'élément (Chaman) ; maintenir pour la roue.
Y : accessoires.
O : afficher/masquer l'ATH ; Maj + O : réglages de l'ATH.
Dans l'arbre : glisser pour déplacer, molette pour zoomer, C pour centrer. Si la fenêtre dépasse l'écran (grande échelle d'interface), défilez avec la molette hors de l'arbre ou Page préc./suiv.
Dans le grimoire : ↑/↓ changent de chapitre ; cliquez sur un objet pour sa recette ; Retour arrière ou bouton latéral de la souris pour revenir ; ←/→ changent de recette.
U (dans un inventaire, sur un objet d'Aptitudes) : ouvre sa page dans le grimoire. Onglets en haut : Bestiaire, Progression, Recherche et Signets (☆ sur n'importe quelle page).
Tout est modifiable dans Options → Contrôles.""",
    """K: Attribute und Fertigkeiten.
J: Rollen und Talentbaum.
V / B: aktive Fähigkeiten der Hauptrolle.
N / M: aktive Fähigkeiten der Nebenrolle.
Z: Signaturfähigkeit (Meister).
R: ultimative Fähigkeit (Stufe Ultimativ).
H: legendäre Fähigkeit.
G: Element wechseln (Schamane); halten für das Rad.
Y: Accessoires.
O: HUD umschalten; Umschalt + O: HUD-Einstellungen.
Im Baum: Ziehen zum Verschieben, Mausrad zum Zoomen, C zum Zentrieren. Passt das Fenster nicht (große GUI-Skalierung), scrolle mit dem Mausrad außerhalb des Baums oder Bild auf/ab.
Im Grimoire: ↑/↓ wechseln das Kapitel; ein Klick auf einen Gegenstand zeigt sein Rezept; Rücktaste oder seitliche Maustaste gehen zurück; ←/→ wechseln das Rezept.
U (in einem Inventar, über einem Aptitudes-Gegenstand): öffnet seine Seite im Grimoire. Reiter oben: Bestiarium, Fortschritt, Suche und Lesezeichen (☆ auf jeder Seite).
Alles lässt sich unter Optionen → Steuerung ändern."""))

chapter('bonfire', ('A Fogueira', 'Le feu de camp', 'Das Leuchtfeuer'), (
    """Consulte a receita da Fogueira clicando em seu ícone no grimório ou no livro de receitas do jogo.

Descansar (clique direito): restaura toda a vida e o mana, define seu ponto de renascimento, reabastece os Frascos de Estus e de Éter e abre a tela de subida de nível.

Subir de nível: pontos de atributo faltantes são comprados como níveis de alma, pagando níveis comuns de experiência. Cada nível de alma custa 1 + nível/6 níveis de XP (máx. 10), e a cada 3 níveis de alma você ganha 1 ponto.

Mancha de XP: ao morrer, sua XP fica onde você caiu (chamas de alma que só você vê). Volte para recuperá-la antes de morrer novamente.

Ritual: use uma Oferenda de Renovação na Fogueira para poder trocar uma de suas classes.""",
    """Consultez la recette du feu de camp en cliquant sur son icône dans le grimoire ou dans le livre de recettes du jeu.

Repos (clic droit) : restaure toute la santé et le mana, définit votre réapparition, remplit vos Fioles d'Estus et d'éther et ouvre l'écran de montée de niveau.

Monter de niveau : les points d'attribut manquants s'achètent en niveaux d'âme contre des niveaux d'expérience ordinaires. Chaque niveau d'âme coûte 1 + niveau/6 niveaux d'XP (max 10), et tous les 3 niveaux d'âme accordent 1 point.

Trace d'XP : à votre mort, l'XP reste sur place (des flammes d'âme visibles de vous seul). Récupérez-la avant de mourir à nouveau.

Rituel : utilisez une Offrande de renouveau au feu de camp pour pouvoir changer un de vos rôles.""",
    """Das Leuchtfeuerrezept findest du per Klick auf sein Symbol im Grimoire oder im Rezeptbuch des Spiels.

Rasten (Rechtsklick): Stellt Leben und Mana vollständig wieder her, setzt den Wiederbelebungspunkt, füllt Estus- und Ätherflakons auf und öffnet den Stufenaufstieg.

Stufenaufstieg: Fehlende Attributpunkte kaufst du als Seelenstufen mit normalen Erfahrungsstufen. Jede Seelenstufe kostet 1 + Stufe/6 EP-Stufen (max. 10); je 3 Seelenstufen erhältst du 1 Punkt.

EP-Fleck: Beim Tod bleiben deine EP am Todesort (Seelenflammen, die nur du siehst). Hole sie vor dem nächsten Tod zurück.

Ritual: Nutze eine Opfergabe der Erneuerung am Leuchtfeuer, um eine deiner Rollen wechseln zu können."""))

chapter('attributes', ('Atributos', 'Attributs', 'Attribute'), (
    """Oito atributos estilo Souls (tela K):
Vigor: vida máxima.
Mente: mana máximo e regeneração.
Resistência: armadura.
Força: dano corpo a corpo.
Destreza: velocidade de ataque.
Inteligência: dano mágico.
Fé: menor recarga de todas as habilidades (limite global de 60%%).
Sorte: saque e probabilidades.

Cada classe tem 2 atributos afins (★): +50%% de valor se for a classe principal, +25%% se for secundária.""",
    """Huit attributs de style Souls (écran K) :
Vigueur : santé maximale.
Esprit : mana maximal et régénération.
Endurance : armure.
Force : dégâts de mêlée.
Dextérité : vitesse d'attaque.
Intelligence : dégâts magiques.
Foi : recharge réduite de toutes les capacités (limite globale de 60%%).
Chance : butin et probabilités.

Chaque rôle possède 2 attributs d'affinité (★) : +50%% de valeur pour le rôle principal, +25%% pour le secondaire.""",
    """Acht Attribute im Souls-Stil (Bildschirm K):
Vitalität: maximales Leben.
Geist: maximales Mana und Regeneration.
Ausdauer: Rüstung.
Stärke: Nahkampfschaden.
Geschicklichkeit: Angriffsgeschwindigkeit.
Intelligenz: magischer Schaden.
Glaube: kürzere Abklingzeit aller Fähigkeiten (globale Grenze 60%%).
Glück: Beute und Wahrscheinlichkeiten.

Jede Rolle hat 2 verwandte Attribute (★): +50%% Wert bei der Hauptrolle, +25%% bei der Nebenrolle."""))

chapter('skills', ('Habilidades por uso', 'Compétences par usage', 'Fertigkeiten durch Nutzung'), (
    """Elas evoluem ao jogar: Mineração, Escavação, Corte de madeira, Agricultura, Combate, Arco e flecha, Defesa, Agilidade, Pesca e Encantamento.

Cada nível concede um pequeno bônus passivo (velocidade de mineração, armadura, dano de flechas…). A cada 10 níveis você libera um MARCO: visão noturna ao minerar, replantio automático, derrubar árvores inteiras, flechas perfurantes, segunda chance ao morrer… Passe o mouse sobre cada habilidade na tela K para vê-los.

Repetir a MESMA fonte com muita frequência (o mesmo tipo de criatura, o mesmo atacante, pesca contínua) concede cada vez menos XP: fazendas de criaturas e pesca AFK não são eficientes. O jogo normal não é afetado.

COMBOS: golpes corpo a corpo encadeados em criaturas (em até 2.5 s) somam +3%% de dano cada (máx. +15%%). Com 5 golpes, o próximo é uma FINALIZAÇÃO conforme a categoria da classe principal: golpe sísmico (marcial), execução (sombras), corrente arcana (arcana), golpe sagrado que cura (guardiões) ou sobrecarga elétrica (ofícios). Receber um golpe forte quebra o combo.""",
    """Elles progressent en jouant : Minage, Excavation, Bûcheronnage, Agriculture, Combat, Tir à l'arc, Défense, Agilité, Pêche et Enchantement.

Chaque niveau accorde un petit bonus passif (vitesse de minage, armure, dégâts des flèches…). Tous les 10 niveaux, vous débloquez un PALIER : vision nocturne en minant, replantation automatique, abattage d'arbres entiers, flèches perforantes, seconde chance à la mort… Survolez chaque compétence sur l'écran K pour les consulter.

Répéter trop souvent la MÊME source (même type de créature, même attaquant, pêche continue) rapporte de moins en moins d'XP : fermes à créatures et pêche AFK ne sont pas efficaces. Le jeu normal n'est pas affecté.

COMBOS : les coups de mêlée enchaînés sur les créatures (dans les 2.5 s) ajoutent chacun +3%% de dégâts (max +15%%). Après 5 coups, le suivant est un COUP FINAL selon la catégorie du rôle principal : frappe sismique (martial), exécution (ombre), chaîne arcanique (arcanique), frappe sacrée qui soigne (gardiens) ou surcharge électrique (artisanat). Subir un coup puissant brise le combo.""",
    """Sie steigen beim Spielen: Bergbau, Graben, Holzfällen, Landwirtschaft, Nahkampf, Bogenschießen, Verteidigung, Beweglichkeit, Angeln und Verzaubern.

Jede Stufe gewährt einen kleinen passiven Bonus (Abbaugeschwindigkeit, Rüstung, Pfeilschaden…). Alle 10 Stufen schaltest du einen MEILENSTEIN frei: Nachtsicht beim Bergbau, automatisches Nachpflanzen, ganze Bäume fällen, durchdringende Pfeile, eine zweite Chance beim Tod… Fahre auf Bildschirm K über die Fertigkeiten, um die Boni zu sehen.

Wiederholst du zu oft DIESELBE Quelle (denselben Kreaturentyp, denselben Angreifer, ununterbrochenes Angeln), gibt es immer weniger EP: Kreaturenfarmen und AFK-Angeln sind ineffizient. Normales Spielen bleibt unbeeinflusst.

KOMBOS: Verkettete Nahkampftreffer gegen Kreaturen (innerhalb von 2.5 s) geben jeweils +3%% Schaden (max. +15%%). Nach 5 Treffern ist der nächste ein ABSCHLUSS nach der Kategorie deiner Hauptrolle: Erdbebenschlag (kriegerisch), Hinrichtung (Schatten), arkane Kette (arkan), heilender heiliger Schlag (Wächter) oder elektrische Überladung (Handwerk). Ein schwerer erlittener Treffer bricht die Kombo ab."""))

chapter('roles', ('Classes', 'Rôles', 'Rollen'), (
    """Há 20 classes em 5 categorias (Marcial, Arcana, Sombras, Guardiões e Ofícios). Você escolhe uma classe PRINCIPAL e uma SECUNDÁRIA (tela J); a secundária ganha XP pela metade.

Cada classe tem um item característico (usá-lo concede XP), um recurso próprio (Fúria, Concentração, Harmonia…; em 50%% potencializa a próxima habilidade), um conjunto de armadura e uma mecânica única.

Sinergia: duas classes da mesma categoria concedem +15%% de XP de classe; categorias diferentes concedem +15 de mana.

Preencher um espaço vazio é grátis. Para SUBSTITUIR uma classe escolhida, é necessário o ritual da Fogueira com uma Oferenda de Renovação.""",
    """Il existe 20 rôles dans 5 catégories (Martial, Arcanique, Ombre, Gardiens, Artisanat). Vous choisissez un rôle PRINCIPAL et un SECONDAIRE (écran J) ; le secondaire gagne l'XP deux fois moins vite.

Chaque rôle possède son objet caractéristique (l'utiliser donne de l'XP), sa ressource (Fureur, Concentration, Harmonie… ; à 50%%, elle renforce la capacité suivante), un ensemble d'armure et une mécanique unique.

Synergie : deux rôles de même catégorie accordent +15%% d'XP de rôle ; des catégories différentes donnent +15 de mana.

Remplir un emplacement vide est gratuit. Pour REMPLACER un rôle choisi, il faut le rituel du feu de camp avec une Offrande de renouveau.""",
    """Es gibt 20 Rollen in 5 Kategorien (Kriegerisch, Arkan, Schatten, Wächter, Handwerk). Du wählst eine HAUPT- und eine NEBENROLLE (Bildschirm J); die Nebenrolle erhält EP mit halber Geschwindigkeit.

Jede Rolle hat ihren typischen Gegenstand (Nutzung gewährt EP), eine eigene Ressource (Zorn, Fokus, Harmonie…; ab 50%% verstärkt sie die nächste Fähigkeit), ein Rüstungsset und eine eigene Mechanik.

Synergie: Zwei Rollen derselben Kategorie geben +15%% Rollen-EP; verschiedene Kategorien geben +15 Mana.

Ein freier Rollenplatz kann kostenlos belegt werden. Um eine gewählte Rolle zu ERSETZEN, brauchst du das Leuchtfeuerritual mit einer Opfergabe der Erneuerung."""))

chapter('tree', ('Árvore de talentos', 'Arbre de talents', 'Talentbaum'), (
    """A árvore de cada classe combina nós básicos, um nó lendário, filas de evolução e caminhos aprofundados:
• Passivas à esquerda, Caminhos no centro e Ativas à direita.
• Cada nó exige ao menos um grau no pré-requisito; as linhas mostram a rota.
• Três caminhos exclusivos: siga apenas UM por classe. O botão «Caminhos» mostra os sete escalões, a bifurcação no nível 32 e a pedra angular no 50. Veja «Caminhos e pedras angulares».
• Quatro ativas básicas e quatro da evolução: equipe duas por classe com Espaço 1 / Espaço 2.
• Reativas: passivas acionadas ao receber dano, abater ou realizar outras ações.
• Lendária: nó de nível 25, ativado com H.

PONTOS padrão: 1 no nível 1 e 3 a cada 3 níveis de classe; 51 no nível 50. Mestre soma 10 e Definitivo soma 5: até 66. Não é possível aprender tudo.""",
    """L'arbre de chaque rôle combine nœuds de base, nœud légendaire, rangées d'évolution et voies approfondies :
• Passifs à gauche, Voies au centre et Actifs à droite.
• Chaque nœud demande au moins un rang dans son prérequis ; les lignes montrent le chemin.
• Trois voies exclusives : suivez-en UNE par rôle. Le bouton «Voies» affiche les sept paliers, la bifurcation au niveau 32 et la pierre angulaire au 50. Voir «Voies et pierres angulaires».
• Quatre capacités actives de base et quatre d'évolution : équipez-en deux par rôle avec Emplacement 1 / Emplacement 2.
• Réactifs : passifs déclenchés par les dégâts subis, éliminations ou autres actions.
• Légendaire : nœud de niveau 25, activé avec H.

POINTS par défaut : 1 au niveau 1 et 3 tous les 3 niveaux de rôle ; 51 au niveau 50. Maître ajoute 10 et Ultime 5 : jusqu'à 66. Vous ne pouvez pas tout apprendre.""",
    """Der Rollenbaum verbindet Basisknoten, einen legendären Knoten, Entwicklungsreihen und vertiefte Pfade:
• Passive links, Pfade in der Mitte und aktive Fähigkeiten rechts.
• Jeder Knoten erfordert mindestens einen Rang in seinem Vorgänger; die Linien zeigen den Weg.
• Drei exklusive Pfade: Folge nur EINEM pro Rolle. Die Schaltfläche «Pfade» zeigt alle sieben Stufen, die Verzweigung auf Stufe 32 und den Schlüsselstein auf Stufe 50. Siehe «Pfade und Schlüsselsteine».
• Vier aktive Basisfähigkeiten und vier durch Entwicklung: Rüste zwei pro Rolle mit Platz 1 / Platz 2 aus.
• Reaktive: Passive Fähigkeiten, die durch erlittenen Schaden, Tötungen oder andere Aktionen ausgelöst werden.
• Legendär: Knoten auf Stufe 25, ausgelöst mit H.

Standard-PUNKTE: 1 auf Stufe 1 und 3 alle 3 Rollenstufen; 51 auf Stufe 50. Meister fügt 10 und Ultimativ 5 hinzu: bis zu 66. Du kannst nicht alles erlernen."""))
for locale in LOCALES:
    TRANSLATIONS[locale]['guide.aptitudes.tree.body'] += guide_extra(locale)

chapter('evolution', ('Evolução', 'Évolution', 'Entwicklung'), (
    """Cada classe pode evoluir duas vezes:
• MESTRE: nível 20, concluir a prova da classe (abates com sua arma, usos de habilidades…) e um Emblema de Maestria. Libera a característica (Z), +1 grau nos nós e uma arma nova.
• DEFINITIVO: nível 30, ter derrotado um chefe (Wither, Dragão ou Defensor) com a classe ativa e um Núcleo Definitivo. Libera a definitiva (R), e mais um grau.

O botão Evoluir fica na tela J (a dica mostra o que falta).""",
    """Chaque rôle peut évoluer deux fois :
• MAÎTRE : niveau 20, terminer l'épreuve du rôle (éliminations avec son arme, capacités utilisées…) et un Emblème de maîtrise. Débloque la signature (Z), +1 rang aux nœuds et une nouvelle arme.
• ULTIME : niveau 30, avoir vaincu un boss (Wither, Dragon ou Warden) avec le rôle actif et un Noyau ultime. Débloque l'ultime (R), et un rang supplémentaire.

Le bouton Évoluer est sur l'écran J (son infobulle indique ce qui manque).""",
    """Jede Rolle kann sich zweimal entwickeln:
• MEISTER: Stufe 20, die Rollenprüfung abschließen (Tötungen mit der Rollenwaffe, Fähigkeitsnutzungen…) und ein Meisterschaftsemblem. Schaltet die Signatur (Z), +1 Rang auf Knoten und eine neue Waffe frei.
• ULTIMATIV: Stufe 30, einen Boss (Wither, Drache oder Warden) mit aktiver Rolle besiegt haben und ein Ultimativer Kern. Schaltet die ultimative Fähigkeit (R), und einen weiteren Rang frei.

Die Schaltfläche Entwickeln findest du auf Bildschirm J (der Tooltip zeigt fehlende Voraussetzungen)."""))

chapter('weapons', ('Armas de evolução', "Armes d'évolution", 'Entwicklungswaffen'), (
    """Ao evoluir para Mestre, você recebe uma arma nova da classe. Ela aparece na fila superior da árvore, ao lado da característica. O Definitivo não concede mais arma.

• Classes corpo a corpo: uma lâmina de diamante que, com a classe ativa, cria um corte de sua cor e carrega o recurso.
• Classes mágicas ou à distância: um foco de disparo instantâneo (7 de dano + 0.2 por nível de classe) que custa mana.

Se perder a arma, selecione-a na árvore e pressione Resgatar (apenas se ela não estiver no inventário ou baú do Ender).""",
    """En évoluant au stade Maître, vous recevez une nouvelle arme de votre rôle. Elle apparaît dans la rangée supérieure de l'arbre, près de la signature. Le stade Ultime n'octroie plus d'arme.

• Rôles de mêlée : une lame en diamant qui, avec le rôle actif, produit un balayage coloré et charge sa ressource.
• Rôles magiques ou à distance : un focaliseur à tir instantané (7 dégâts + 0.2 par niveau de rôle), qui coûte du mana.

Si vous la perdez, sélectionnez-la dans l'arbre et appuyez sur Réclamer (seulement si elle n'est pas déjà dans votre inventaire ou coffre de l'Ender).""",
    """Bei der Entwicklung zum Meister erhältst du eine neue Rollenwaffe. Sie erscheint in der obersten Baumreihe neben der Signatur. Ultimativ vergibt keine Waffe mehr.

• Nahkampfrollen: Eine Diamantklinge, die bei aktiver Rolle einen farbigen Schwung erzeugt und die Rollenressource lädt.
• Magische oder Fernkampfrollen: Ein Sofortschuss-Fokus (7 Schaden + 0.2 pro Rollenstufe), der Mana kostet.

Verlierst du die Waffe, wähle sie im Baum und drücke Abholen (nur wenn sie nicht schon im Inventar oder in der Endertruhe liegt)."""))

chapter('elements', ('Xamã', 'Chaman', 'Schamane'), (
    """O Xamã domina até 3 dos 5 elementos base (nos níveis 1, 10 e 20): Fogo, Água, Vento, Relâmpago e Terra. A cada 5 níveis você ganha uma troca para substituir um elemento por outro (J → Elementos).

G alterna o elemento ativo; segure para abrir a roda e escolher um.

MISTURA: ao lançar uma habilidade elemental, o elemento fica carregado por 4 s. Troque de elemento e lance Projétil, Explosão, Rajada ou Lança: ela sai como a fusão dos dois. O HUD mostra o que está carregado.
Fogo+Terra: Magma · Fogo+Água: Caldeira · Fogo+Vento: Incêndio · Fogo+Relâmpago: Plasma · Água+Vento: Gelo · Água+Terra: Madeira · Água+Relâmpago: Descarga · Vento+Terra: Avalanche · Vento+Relâmpago: Tempestade · Terra+Relâmpago: Ímã.

VANTAGEM: Fogo > Vento > Relâmpago > Terra > Água > Fogo. Você causa 20%% mais dano às criaturas do elemento fraco e 15%% menos às do forte.

EVOLUÇÃO: causar dano a inimigos com um elemento (ou curar um aliado) aumenta a afinidade dele. Com 150 chega ao nível 2 e ganha uma passiva de combate que funciona com o elemento ativo; com 600, o nível 3 acrescenta uma utilidade que funciona sempre. Uma fusão dá metade a cada base, e repetir o mesmo alvo rende cada vez menos. Veja em J → Elementos.

AMBIENTE: +10%% de dano para Água na chuva, Fogo no Nether, Terra no subterrâneo e Sombra à noite.

LUZ E SOMBRA: no nível 40 você escolhe um dos dois e no 50 ganha o outro, em espaços próprios. Não têm vantagem nem desvantagem, e só estas misturas.
Luz+Fogo: Chama Sagrada · Luz+Água: Água Benta · Sombra+Terra: Fosso · Sombra+Vento: Sussurro.

TÉCNICA (nível 40 da classe, elemento no nível 3)
Supernova: após 1 s, explosão em 7 blocos, 18 de dano e 6 s de fogo. Oceano: onda de 10 blocos, 10 de dano, arrasta inimigos e cura 6 em você e nos aliados. Furacão: 4 s, 3 de dano por segundo, puxa inimigos. Tempestade: 8 raios de 5 em 4 s. Gaia: 8 blocos, 10 de dano, imobiliza por 2 s e dá Absorção II por 8 s. Sol: 6 s em 8 blocos, 3 de dano por segundo (dobro em mortos-vivos) e cura 1. Vazio: 5 s onde você olha, 3 de dano por segundo, Cegueira e Lentidão II.

TOTEM
Fogo e Luz atiram no inimigo mais próximo com o efeito normal. Água não ataca: cura 1 nos aliados a até 6 blocos. Vento empurra em 4 blocos. Relâmpago atinge 2 inimigos com 60%% do dano. Terra atira, desacelera e dá +2 de armadura aos aliados próximos. Sombra atira e causa Fraqueza e Cegueira.

FORMA
Fogo: imune ao fogo, e quem te acerta queima por 3 s. Água: 1 de vida a cada 2 s. Vento: +20%% de velocidade e pulos mais altos. Relâmpago: 25%% de chance de saltar para outro inimigo (3 de dano). Terra: Resistência II, mas −15%% de velocidade. Luz: seus golpes curam 1 nos aliados a até 6 blocos. Sombra: 15%% de chance de esquivar de criaturas.

SUPREMAS (Definitiva, seus elementos no nível 2)
Desintegração (Terra, Fogo, Vento): raio de 24 blocos, 24 de dano. Dilúvio celeste (Água, Relâmpago, Vento): 8 s em 10 blocos, 3 de dano por segundo, Lentidão, um raio de 4 por segundo e cura 1 nos aliados. Dualidade (Luz, Sombra): 6 s em 10 blocos, 3 de dano por segundo, metade repartida como cura, e uma explosão final de 10.""",
    """Le Chaman maîtrise jusqu'à 3 des 5 éléments de base (aux niveaux 1, 10 et 20) : Feu, Eau, Vent, Foudre et Terre. Tous les 5 niveaux, vous gagnez un échange pour remplacer un élément par un autre (J → Éléments).

G change l'élément actif ; maintenez-la pour ouvrir la roue et en choisir un.

MÉLANGE : quand vous lancez une capacité élémentaire, son élément reste chargé pendant 4 s. Changez d'élément et lancez Trait, Explosion, Barrage ou Lance : elle sort comme la fusion des deux. L'affichage montre ce qui est chargé.
Feu+Terre : Magma · Feu+Eau : Caldeira · Feu+Vent : Incendie · Feu+Foudre : Plasma · Eau+Vent : Glace · Eau+Terre : Bois · Eau+Foudre : Décharge · Vent+Terre : Avalanche · Vent+Foudre : Tempête · Terre+Foudre : Aimant.

AVANTAGE : Feu > Vent > Foudre > Terre > Eau > Feu. Vous infligez 20%% de dégâts en plus aux créatures de l'élément faible et 15%% de moins à celles du fort.

ÉVOLUTION : blesser des ennemis avec un élément (ou soigner un allié) augmente son affinité. À 150, il atteint le niveau 2 et gagne un passif de combat qui agit quand l'élément est actif ; à 600, le niveau 3 ajoute une utilité permanente. Une fusion donne la moitié à chaque base, et répéter la même cible rapporte de moins en moins. Tout est visible dans J → Éléments.

ENVIRONNEMENT : +10%% de dégâts pour l'Eau sous la pluie, le Feu dans le Nether, la Terre sous terre et l'Ombre la nuit.

LUMIÈRE ET OMBRE : au niveau 40, vous choisissez l'un des deux et au niveau 50 vous obtenez l'autre, dans des emplacements à part. Ils n'ont ni avantage ni faiblesse, et seulement ces mélanges.
Lumière+Feu : Flamme sacrée · Lumière+Eau : Eau bénite · Ombre+Terre : Fosse · Ombre+Vent : Murmure.

TECHNIQUE (niveau 40 du rôle, élément au niveau 3)
Supernova : après 1 s, explosion à 7 blocs, 18 dégâts et 6 s de feu. Océan : vague de 10 blocs, 10 dégâts, emporte les ennemis et vous rend 6, ainsi qu'aux alliés. Ouragan : 4 s, 3 dégâts par seconde, attire les ennemis. Orage : 8 éclairs de 5 en 4 s. Gaïa : 8 blocs, 10 dégâts, immobilise 2 s et donne Absorption II pendant 8 s. Soleil : 6 s à 8 blocs, 3 dégâts par seconde (le double aux morts-vivants) et soigne 1. Néant : 5 s là où vous regardez, 3 dégâts par seconde, Cécité et Lenteur II.

TOTEM
Feu et Lumière tirent sur l'ennemi le plus proche avec leur effet normal. Eau n'attaque pas : elle rend 1 aux alliés à 6 blocs. Vent repousse à 4 blocs. Foudre touche 2 ennemis avec 60%% des dégâts. Terre tire, ralentit et donne +2 d'armure aux alliés proches. Ombre tire et cause Faiblesse et Cécité.

FORME
Feu : immunisé au feu, et qui vous frappe brûle 3 s. Eau : 1 de santé toutes les 2 s. Vent : +20%% de vitesse et sauts plus hauts. Foudre : 25%% de chances de sauter vers un autre ennemi (3 dégâts). Terre : Résistance II, mais −15%% de vitesse. Lumière : vos coups rendent 1 aux alliés à 6 blocs. Ombre : 15%% de chances d'esquiver les créatures.

SUPRÊMES (Ultime, leurs éléments au niveau 2)
Désintégration (Terre, Feu, Vent) : rayon de 24 blocs, 24 dégâts. Déluge céleste (Eau, Foudre, Vent) : 8 s à 10 blocs, 3 dégâts par seconde, Lenteur, un éclair de 4 par seconde et soigne 1 aux alliés. Dualité (Lumière, Ombre) : 6 s à 10 blocs, 3 dégâts par seconde, la moitié partagée en soins, et une explosion finale de 10.""",
    """Der Schamane meistert bis zu 3 der 5 Grundelemente (auf Stufe 1, 10 und 20): Feuer, Wasser, Wind, Blitz und Erde. Alle 5 Stufen erhältst du einen Wechsel, um ein Element durch ein anderes zu ersetzen (J → Elemente).

G wechselt das aktive Element; halte die Taste, um das Rad zu öffnen und eines zu wählen.

MISCHEN: Wirkst du eine Elementarfähigkeit, bleibt ihr Element 4 s lang geladen. Wechsle das Element und wirke Geschoss, Ausbruch, Salve oder Lanze: Sie erscheint als Fusion beider. Das HUD zeigt, was geladen ist.
Feuer+Erde: Magma · Feuer+Wasser: Caldera · Feuer+Wind: Lauffeuer · Feuer+Blitz: Plasma · Wasser+Wind: Eis · Wasser+Erde: Holz · Wasser+Blitz: Entladung · Wind+Erde: Lawine · Wind+Blitz: Unwetter · Erde+Blitz: Magnet.

VORTEIL: Feuer > Wind > Blitz > Erde > Wasser > Feuer. Du verursachst 20%% mehr Schaden an Kreaturen des schwächeren Elements und 15%% weniger an denen des stärkeren.

ENTWICKLUNG: Verletzt du Gegner mit einem Element (oder heilst einen Verbündeten), steigt seine Affinität. Bei 150 erreicht es Stufe 2 und erhält eine Kampfpassive, die bei aktivem Element wirkt; bei 600 bringt Stufe 3 einen Nutzen, der immer wirkt. Eine Fusion gibt jeder Basis die Hälfte, und dasselbe Ziel bringt immer weniger. Du siehst es unter J → Elemente.

UMGEBUNG: +10%% Schaden für Wasser im Regen, Feuer im Nether, Erde unter Tage und Schatten bei Nacht.

LICHT UND SCHATTEN: Auf Stufe 40 wählst du eines der beiden, auf Stufe 50 erhältst du das andere, in eigenen Plätzen. Sie haben weder Vor- noch Nachteil und nur diese Mischungen.
Licht+Feuer: Heilige Flamme · Licht+Wasser: Weihwasser · Schatten+Erde: Grube · Schatten+Wind: Flüstern.

TECHNIK (Rollenstufe 40, Element auf Stufe 3)
Supernova: nach 1 s Explosion im Umkreis von 7 Blöcken, 18 Schaden und 6 s Feuer. Ozean: Welle über 10 Blöcke, 10 Schaden, reißt Feinde mit und heilt dich und Verbündete um 6. Hurrikan: 4 s, 3 Schaden pro Sekunde, zieht Feinde an. Gewitter: 8 Blitze zu je 5 in 4 s. Gaia: 8 Blöcke, 10 Schaden, hält 2 s fest und gibt 8 s Absorption II. Sonne: 6 s in 8 Blöcken, 3 Schaden pro Sekunde (doppelt gegen Untote) und heilt 1. Leere: 5 s dort, wohin du siehst, 3 Schaden pro Sekunde, Blindheit und Langsamkeit II.

TOTEM
Feuer und Licht schießen mit ihrem üblichen Effekt auf den nächsten Feind. Wasser greift nicht an: Es heilt Verbündete in 6 Blöcken um 1. Wind stößt in 4 Blöcken weg. Blitz trifft 2 Feinde mit 60%% des Schadens. Erde schießt, verlangsamt und gibt nahen Verbündeten +2 Rüstung. Schatten schießt und verursacht Schwäche und Blindheit.

GESTALT
Feuer: immun gegen Feuer, und wer dich trifft, brennt 3 s. Wasser: 1 Leben alle 2 s. Wind: +20%% Tempo und höhere Sprünge. Blitz: 25%% Chance, auf einen weiteren Feind überzuspringen (3 Schaden). Erde: Resistenz II, aber −15%% Tempo. Licht: Deine Treffer heilen Verbündete in 6 Blöcken um 1. Schatten: 15%% Chance, Kreaturen auszuweichen.

HÖCHSTE FÄHIGKEITEN (Ultimative, ihre Elemente auf Stufe 2)
Desintegration (Erde, Feuer, Wind): Strahl über 24 Blöcke, 24 Schaden. Himmelsflut (Wasser, Blitz, Wind): 8 s in 10 Blöcken, 3 Schaden pro Sekunde, Langsamkeit, ein Blitz zu 4 pro Sekunde und heilt Verbündete um 1. Dualität (Licht, Schatten): 6 s in 10 Blöcken, 3 Schaden pro Sekunde, die Hälfte als Heilung verteilt, und ein letzter Ausbruch von 10."""))

chapter('armor', ('Armadura Ascendida', 'Armure ascendée', 'Aufgestiegene Rüstung'), (
    """Existe um único conjunto de 4 peças: a Armadura Ascendida, uma melhora da netherita. Para fabricá-la, use a MESA DE FERRARIA: Modelo de Ascensão + peça de netherita + Coração de Campeão (uma peça por vez).

O Modelo de Ascensão sai dos baús das torres (andares altos), de alguns acampamentos, das Três Torres Senhoriais, de campeões (10%% das vezes) e de um Vale de Arsenal. O Vale é vendido pelo aldeão da guilda, vem de contratos e aparece em baús do Templo do Custódio e de sua cripta.

Com as 4 peças equipadas: −10%% de custo e de recarga e +10%% de dano de habilidades. Além disso, a armadura adota o aspecto da sua classe principal (cada classe tem um efeito próprio).""",
    """Il n'existe qu'un seul ensemble de 4 pièces : l'Armure ascendée, une amélioration de la netherite. Pour la fabriquer, utilisez la TABLE DE FORGERON : Gabarit d'ascension + pièce de netherite + Cœur de champion (une pièce à la fois).

Le Gabarit d'ascension provient des coffres des tours (étages supérieurs), de certains camps, des Trois Tours Seigneuriales, des champions (10 %% du temps) et d'un Bon d'armurerie. Le Bon est vendu par le villageois de guilde, récompense des contrats et se trouve dans des coffres du Temple du Gardien et de sa crypte.

Avec les 4 pièces équipées : −10 %% de coût et de recharge et +10 %% de dégâts de compétences. De plus, l'armure prend l'aspect de votre rôle principal (chaque rôle a un effet propre).""",
    """Es gibt nur ein einziges Set aus 4 Teilen: die Aufgestiegene Rüstung, eine Verbesserung der Netherit-Rüstung. Hergestellt wird sie am SCHMIEDETISCH: Aufstiegsvorlage + Netherit-Teil + Championherz (ein Teil nach dem anderen).

Die Aufstiegsvorlage stammt aus Turmtruhen (obere Stockwerke), aus manchen Lagern, von den Drei Herrentürmen, von Champions (in 10 %% der Fälle) und aus einem Rüstkammergutschein. Den Gutschein verkauft der Gildendorfbewohner; er ist Vertragsbelohnung und liegt in Truhen des Tempels des Wächters und seiner Krypta.

Mit allen 4 Teilen: −10 %% Kosten und Abklingzeit und +10 %% Fähigkeitsschaden. Außerdem nimmt die Rüstung den Aspekt deiner Hauptrolle an (jede Rolle hat einen eigenen Effekt)."""))

chapter('soul_items', ('Itens de alma', "Objets d'âme", 'Seelengegenstände'), (
    """Fragmento de Alma: material básico. Deixado por monstros (veja Saque).
Frasco de Estus: 5 cargas; cura 8 de vida.
Frasco de Éter: 5 cargas; restaura 40%% de mana.
(Os frascos são reabastecidos ao descansar na Fogueira.)
Ferramentas de alma: consulte suas receitas no grimório. Picareta e pá quebram 3×3 ao agachar; o machado derruba a árvore inteira ao agachar; a enxada colhe e replanta 3×3.
Oferenda de Renovação: permite trocar uma classe (ritual da Fogueira).
Vale de Arsenal: concede uma peça do conjunto da classe principal.""",
    """Fragment d'âme : matériau de base. Lâché par les monstres (voir Butin).
Fiole d'Estus : 5 charges ; rend 8 de santé.
Fiole d'éther : 5 charges ; restaure 40%% de mana.
(Les fioles se remplissent en vous reposant au feu de camp.)
Outils d'âme : consultez leurs recettes dans le grimoire. Pioche et pelle cassent sur 3×3 accroupi ; la hache abat l'arbre entier accroupi ; la houe récolte et replante sur 3×3.
Offrande de renouveau : permet de changer un rôle (rituel du feu de camp).
Bon d'armurerie : donne une pièce de l'ensemble de votre rôle principal.""",
    """Seelensplitter: Grundmaterial. Beute von Monstern (siehe Beute).
Estusflakon: 5 Ladungen; heilt 8 Leben.
Ätherflakon: 5 Ladungen; stellt 40%% Mana wieder her.
(Flakons werden beim Rasten am Leuchtfeuer aufgefüllt.)
Seelenwerkzeuge: Rezepte findest du im Grimoire. Spitzhacke und Schaufel bauen beim Schleichen 3×3 ab; die Axt fällt beim Schleichen den ganzen Baum; die Hacke erntet und pflanzt auf 3×3 nach.
Opfergabe der Erneuerung: Erlaubt einen Rollenwechsel (Leuchtfeuerritual).
Rüstkammergutschein: Gibt ein Rüstungsteil deiner Hauptrolle."""))

chapter('accessories', ('Acessórios', 'Accessoires', 'Accessoires'), (
    """Tecla Y: 2 espaços de anel e 1 de amuleto. Mantidos ao morrer.
Anéis: Força (+1.5 de dano), Vitalidade (+4 de vida), Agilidade (+8%% de velocidade), Mana (+30), Vampiro (5%% de roubo de vida), Fortuna (+2 de sorte).
Amuletos: Guardião (+3 de armadura), Fênix (evita a morte a cada 10 min), Arcano (−10%% de recarga), Bosque (cura fora de combate), Troféu do Caçador (+25%% de dano contra elites).

Clique nos ícones dos acessórios para consultar as receitas reais do jogo, os ingredientes e os detalhes.""",
    """Touche Y : 2 emplacements d'anneau et 1 d'amulette. Conservés à la mort.
Anneaux : Force (+1.5 dégâts), Vitalité (+4 de santé), Vélocité (+8%% de vitesse), Mana (+30), Vampire (5%% de vol de vie), Fortune (+2 de chance).
Amulettes : Gardien (+3 d'armure), Phénix (évite la mort toutes les 10 min), Arcanique (−10%% de recharge), Bosquet (soigne hors combat), Trophée du chasseur (+25%% de dégâts aux élites).

Cliquez sur les icônes des accessoires pour consulter les recettes réelles du jeu, les ingrédients et les détails.""",
    """Taste Y: 2 Ringplätze und 1 Amulettplatz. Bleiben beim Tod erhalten.
Ringe: Stärke (+1.5 Schaden), Vitalität (+4 Leben), Flinkheit (+8%% Geschwindigkeit), Mana (+30), Vampir (5%% Lebensraub), Glück (+2 Glück).
Amulette: Wächter (+3 Rüstung), Phönix (rettet alle 10 Min. vor dem Tod), Arkan (−10%% Abklingzeit), Hain (Heilung außerhalb des Kampfes), Jagdtrophäe (+25%% Schaden gegen Elitegegner).

Klicke auf die Accessoire-Symbole, um die tatsächlichen Spielrezepte, Zutaten und Details zu sehen."""))

chapter('elites', ('Elites e campeões', 'Élites et champions', 'Elitegegner und Champions'), (
    """A chance básica de monstros ELITES é de 8%% (nome visível, vida dobrada e 1-2 modificadores: Veloz, Blindado, Vampírico, Brutal, Regenerador, Explosivo, Gélido, Teleportador, Gigante).

Algumas elites são CAMPEÕES (3 modificadores, vida quadruplicada e barra de chefe). Toda torre tem um esqueleto campeão no topo.

Elites deixam Fragmentos de Alma e, na metade das vezes, Essência de Elite. Campeões deixam Fragmentos de Alma, um Coração de Campeão, 2-3 Essências e, em 10%% das vezes, um Modelo de Ascensão.""",
    """La chance de base d'apparition des monstres ÉLITES est de 8%% (nom visible, santé doublée et 1-2 modificateurs : Rapide, Blindé, Vampirique, Brutal, Régénérant, Explosif, Glacial, Insaisissable, Géant).

Certains élites sont des CHAMPIONS (3 modificateurs, quatre fois la santé et une barre de boss). Chaque tour abrite un squelette champion sur son toit.

Les élites lâchent des Fragments d'âme et, une fois sur deux, de l'Essence d'élite. Les champions lâchent des Fragments d'âme, un Cœur de champion, 2-3 Essences et, 10%% du temps, un Gabarit d'ascension.""",
    """Die Grundchance für ELITE-Monster beträgt 8%% (sichtbarer Name, doppeltes Leben und 1-2 Modifikatoren: Flink, Gepanzert, Vampirisch, Brutal, Regenerierend, Explosiv, Frostig, Teleportierend, Riesig).

Einige Elitegegner sind CHAMPIONS (3 Modifikatoren, vierfaches Leben und Bossleiste). Jeder Turm hat einen Skelettchampion auf dem Dach.

Elitegegner lassen Seelensplitter und in der Hälfte der Fälle Eliteessenz fallen. Champions lassen Seelensplitter, ein Championsherz, 2-3 Essenzen und in 10%% der Fälle eine Aufstiegsvorlage fallen."""))

chapter('structures', ('Estruturas', 'Structures', 'Bauwerke'), (
    """TORRE EM RUÍNAS: pátio murado, porão e cinco andares com baús; geradores no segundo e terceiro andar, Sentinela no topo e baú escondido sob lã azul.
SANTUÁRIO DA FOGUEIRA: ruínas com uma Fogueira acesa e um baú (fragmentos, frascos e, às vezes, uma Oferenda).
ACAMPAMENTO: quatro formas e sete tipos — caçadores, bruxos, bandidos, mercadores assaltados, desertores, cultistas do Véu e caçadores de relíquias. Derrote o capitão para cumprir o contrato do tipo.

Só são geradas em terreno novo (chunks inexplorados).

Templo do Custódio (31×31, subterrâneo, de pedra, ardósia profunda ou pedra-negra conforme o anel de Ameaça): derrote o Autômato Antigo do átrio, supere a sala de provas e abra a Porta do Custódio com uma Âncora do Véu. O Custódio caído solta quatro chaves de câmara e o Relicário se abre sozinho: dá a cada jogador um Vaso de vida (+1 coração permanente, até 5).""",
    """TOUR EN RUINES : cour murée, sous-sol et cinq étages avec coffres ; générateurs aux étages 2 et 3, Sentinelle sur le toit et coffre caché sous une dalle de laine bleue.
SANCTUAIRE DU FEU : ruines avec un feu de camp allumé et un coffre (fragments, fioles, parfois une Offrande).
CAMP : quatre formes et sept types — chasseurs, sorciers, bandits, marchands pillés, déserteurs, adeptes du Voile et chercheurs de reliques. Vainquez le capitaine pour remplir le contrat du type.

Ces structures n'apparaissent que dans du nouveau terrain (chunks inexplorés).

Temple du Gardien (31×31, souterrain, en pierre, ardoise des abîmes ou pierre noire selon l'anneau de Menace) : vainquez l'Automate antique de l'atrium, surmontez la salle d'épreuves et ouvrez la Porte du Gardien avec une Ancre du voile. Le Gardien vaincu lâche quatre clés de chambre et le Reliquaire s'ouvre alors tout seul : il donne à chaque joueur un Vase de vie (+1 cœur permanent, jusqu'à 5).""",
    """TURMRUINE: ummauerter Hof, Keller und fünf Stockwerke mit Truhen; Spawner in Stockwerk 2 und 3, Wächter auf dem Dach und eine Truhe unter blauer Wolle.
LEUCHTFEUERSCHREIN: Ruinen mit einem entzündeten Leuchtfeuer und einer Truhe (Splitter, Flakons, manchmal eine Opfergabe).
LAGER: vier Formen und sieben Arten — Jäger, Hexenmeister, Banditen, überfallene Händler, Deserteure, Schleierkultisten und Reliquiensucher. Besiege den Hauptmann für den passenden Auftrag.

Sie entstehen nur in neuem Gelände (unerforschten Chunks).

Tempel des Wächters (31×31, unterirdisch, aus Stein, Tiefenschiefer oder Schwarzstein je nach Bedrohungsring): Besiege den Uralten Automaten im Atrium, bestehe den Prüfungsraum und öffne die Tür des Wächters mit einem Schleieranker. Der gefallene Wächter lässt vier Kammerschlüssel fallen und das Reliquiar öffnet sich dann von selbst: Es gibt jedem Spieler ein Lebensgefäß (+1 dauerhaftes Herz, bis zu 5)."""))

chapter('guild', ('Aldeão da guilda', 'Villageois de guilde', 'Gildendorfbewohner'), (
    """Coloque uma Mesa da Guilda perto de um aldeão sem profissão para torná-lo Mestre da Guilda. Consulte a receita real no grimório.

Conforme o nível, vende: Fragmentos de Alma, Frascos de Estus e de Éter, Vales de Arsenal, Oferendas de Renovação, Emblemas de Maestria e Núcleos Definitivos. Compra couro e ossos.

Faça a Mesa da Guilda na bancada. Use a Mesa da Guilda para as demais receitas de Aptitudes.""",
    """Placez une Table de guilde près d'un villageois sans métier pour en faire un Maître de guilde. Consultez la recette réelle dans le grimoire.

Selon son niveau, il vend : Fragments d'âme, Fioles d'Estus et d'éther, Bons d'armurerie, Offrandes de renouveau, Emblèmes de maîtrise et Noyaux ultimes. Il achète du cuir et des os.

Fabriquez la Table de guilde à l’établi. Utilisez-la pour les autres recettes d’Aptitudes.""",
    """Stelle einen Gildentisch neben einen arbeitslosen Dorfbewohner, damit er Gildenmeister wird. Das tatsächliche Rezept findest du im Grimoire.

Je nach Stufe verkauft er: Seelensplitter, Estus- und Ätherflakons, Rüstkammergutscheine, Opfergaben der Erneuerung, Meisterschaftsembleme und Ultimative Kerne. Er kauft Leder und Knochen.

Baue den Gildentisch an der Werkbank. Nutze ihn für die übrigen Rezepte von Aptitudes."""))

chapter('recipes', ('Receitas', 'Recettes', 'Rezepte'), (
    """Este capítulo mostra o catálogo de receitas lidas do jogo. Busque um item e clique nele para ver os ingredientes, a disposição e a bancada necessária.

Consulte assim a Fogueira, o Grimório, a Oferenda de Renovação, os Frascos de Estus e de Éter, ferramentas de alma, Ficha de expedição, Emblema de Maestria, Núcleo Definitivo, Fragmentos de Alma, Mesa da Guilda e acessórios.

A Armadura Ascendida é feita na mesa de ferraria (veja o capítulo). Para o destilado, veja o capítulo Alquimia. As fichas mostram as receitas reais sincronizadas pelo servidor; não use uma lista de ingredientes fixa.""",
    """Ce chapitre affiche le catalogue des recettes lues dans le jeu. Cherchez un objet et cliquez dessus pour voir les ingrédients, leur disposition et l'atelier nécessaire.

Consultez ainsi le feu de camp, le Grimoire, l'Offrande de renouveau, les Fioles d'Estus et d'éther, les outils d'âme, le Jeton d'expédition, l'Emblème de maîtrise, le Noyau ultime, les Fragments d'âme, la Table de guilde et les accessoires.

L'Armure ascendée se fabrique à la table de forgeron (voir son chapitre). Pour le brassage, voir le chapitre Alchimie. Les fiches affichent les recettes réelles synchronisées par le serveur, plutôt qu'une liste d'ingrédients figée.""",
    """Dieses Kapitel zeigt den aus dem Spiel gelesenen Rezeptkatalog. Suche einen Gegenstand und klicke ihn an, um Zutaten, Anordnung und benötigte Werkbank zu sehen.

So findest du Leuchtfeuer, Grimoire, Opfergabe der Erneuerung, Estus- und Ätherflakons, Seelenwerkzeuge, Expeditionsmarke, Meisterschaftsemblem, Ultimativen Kern, Seelensplitter, Gildentisch und Accessoires.

Die Aufgestiegene Rüstung entsteht am Schmiedetisch (siehe ihr Kapitel). Zum Brauen siehe das Kapitel Alchemie. Die Detailseiten zeigen die tatsächlichen, vom Server synchronisierten Rezepte statt einer festgeschriebenen Zutatenliste."""))

chapter('drops', ('Saque', 'Butin', 'Beute'), (
    """Fragmento de Alma: 5%% dos monstros abatidos por um jogador (+1%% por ponto de sorte); 4 de cada chefe (Wither, Dragão, Defensor, Guardião Ancião).
Elites: 1-2 fragmentos, Essência de Elite (50%%) e mais XP.
Campeões: 4-6 fragmentos, Coração de Campeão, 2-3 Essências e, em 10%% das vezes, um Modelo de Ascensão.
Baús das torres: fragmentos, frascos e itens de classe; nos andares altos, também acessórios, Emblemas e Modelos; no topo, ferramentas de alma, Oferendas e Núcleos Definitivos.
Santuários: fragmentos, frascos e Oferendas. Acampamentos: conforme o acampamento, fragmentos, itens de classe ou Modelos.
Recompensa das Três Torres Senhoriais: Modelos, Coração de Campeão, fragmentos e mais.
O baú de diamante do Templo do Custódio sempre guarda o Damnorath.
Aldeão da guilda: fragmentos, frascos, Vales de Arsenal, Oferendas, Emblemas e Núcleos Definitivos por esmeraldas (os Vales e as Oferendas também pedem fragmentos).""",
    """Fragment d'âme : 5%% des monstres tués par un joueur (+1%% par point de chance) ; 4 par boss (Wither, Dragon, Warden, Grand gardien).
Élites : 1-2 fragments, Essence d'élite (50%%) et plus d'XP.
Champions : 4-6 fragments, Cœur de champion, 2-3 Essences et, 10%% du temps, un Gabarit d'ascension.
Coffres des tours : fragments, fioles et objets de rôle ; aux étages supérieurs, aussi des accessoires, Emblèmes et Gabarits ; au sommet, outils d'âme, Offrandes et Noyaux ultimes.
Sanctuaires : fragments, fioles et Offrandes. Camps : selon le camp, fragments, objets de rôle ou Gabarits.
Récompense des Trois Tours Seigneuriales : Gabarits, Cœur de champion, fragments et plus.
Le coffre en diamant du Temple du Gardien contient toujours le Damnorath.
Villageois de guilde : fragments, fioles, Bons d'armurerie, Offrandes, Emblèmes et Noyaux ultimes contre des émeraudes (les Bons et les Offrandes demandent aussi des fragments).""",
    """Seelensplitter: 5%% der von Spielern getöteten Monster (+1%% pro Glückspunkt); 4 pro Boss (Wither, Drache, Warden, Großer Wächter).
Elitegegner: 1-2 Splitter, Eliteessenz (50%%) und mehr EP.
Champions: 4-6 Splitter, Championsherz, 2-3 Essenzen und in 10%% der Fälle eine Aufstiegsvorlage.
Turmtruhen: Splitter, Flakons und Rollengegenstände; in den oberen Stockwerken auch Accessoires, Embleme und Vorlagen; an der Spitze Seelenwerkzeuge, Opfergaben und Ultimative Kerne.
Schreine: Splitter, Flakons und Opfergaben. Lager: je nach Lager Splitter, Rollengegenstände oder Vorlagen.
Belohnung der Drei Herrentürme: Vorlagen, Championsherz, Splitter und mehr.
Die Diamanttruhe im Tempel des Wächters enthält immer den Damnorath.
Gildendorfbewohner: Splitter, Flakons, Rüstkammergutscheine, Opfergaben, Embleme und Ultimative Kerne gegen Smaragde (Gutscheine und Opfergaben kosten zusätzlich Splitter)."""))

chapter('paths', ('Caminhos e pedras angulares', 'Voies et pierres angulaires', 'Pfade und Schlüsselsteine'), (
    """Cada classe tem três caminhos: A, B e C. Aprender o primeiro grau escolhe UM e bloqueia os outros dois. Reinicie a árvore para mudar de caminho.

Em J, o botão «Caminhos» abre a vista completa da classe selecionada: abas A/B/C, níveis, requisitos e confirmação ao escolher. S1–S3 também aparecem na grade da árvore.

SETE ESCALÕES (níveis padrão):
S1: 10; S2: 14; S3: 20; S4: 26.
S5: nível 32, bifurcação entre S5x/S5y: só é possível aprender UM ramo.
S6: nível 40; requer qualquer ramo S5 e repete o efeito de S4 com potência ×1.5.
S7: pedra angular, nível 50, um único grau; requer S6.
S1–S6 permitem três graus, cada um exigindo cinco níveis a mais. Cada grau custa um ponto.

PEDRAS ANGULARES: cada caminho possui um destes dez modelos. Aprender S7 o ativa na classe principal ou secundária, com indicador no HUD. Valores padrão abaixo; o servidor pode alterá-los:

Carnificina: ao abater, restaura 10%% da vida máxima e concede Pressa II por 5 s.

Baluarte: abaixo de 30%% de vida, concede Absorção II (8 pontos) e Resistência I por 6 s; recarga de 60 s.

Tempestade: críticos e 15%% dos golpes diretos lançam uma faísca de 3 de dano em outro inimigo em 5 blocos; recarga de 1 s.

Sobrecarga: a cada quarta habilidade, não custa mana e tem metade da recarga normal.

Espectro: +5%% de esquiva; após esquivar, o próximo golpe em até 3 s é um crítico garantido.

Detonação: ao abater, causa 4 de dano mágico a inimigos em 3 blocos; sem detonações em cadeia, dano a blocos ou aliados.

Contágio: ao abater, espalha veneno, lentidão, decomposição e fogo da vítima para 2 inimigos em 4 blocos.

Santuário: a cada 5 s, cura você e aliados em 8 blocos em 2 pontos de vida.

Fortuna: ao abater, 25%% de chance de uma tirada extra de saque; elites também têm 10%% de chance de deixar uma esmeralda.

Legião: +1 servo máximo; seus servos curam você em 10%% do dano que causam.

No capítulo Caminhos do grimório, clique em uma classe para ver seus três caminhos com ícones, níveis e pedra angular.""",
    """Chaque rôle possède trois voies : A, B et C. Apprendre le premier rang en choisit UNE et verrouille les deux autres. Réinitialisez l'arbre pour changer de voie.

Dans J, le bouton «Voies» ouvre la vue complète du rôle sélectionné : onglets A/B/C, niveaux, prérequis et confirmation du choix. S1–S3 apparaissent aussi dans la grille de l'arbre.

SEPT PALIERS (niveaux par défaut) :
S1 : 10 ; S2 : 14 ; S3 : 20 ; S4 : 26.
S5 : niveau 32, bifurcation S5x/S5y : vous ne pouvez apprendre qu'UNE branche.
S6 : niveau 40 ; nécessite l'une des branches S5 et reprend l'effet de S4 avec une puissance ×1.5.
S7 : pierre angulaire, niveau 50, un seul rang ; nécessite S6.
S1–S6 permettent trois rangs, chacun exigeant cinq niveaux de plus. Chaque rang coûte un point.

PIERRES ANGULAIRES : chaque voie possède un de ces dix modèles. Apprendre S7 l'active sur le rôle principal ou secondaire, avec un indicateur dans l'ATH. Valeurs par défaut ci-dessous ; le serveur peut les modifier :

Carnage : à l'élimination, rend 10%% de santé maximale et accorde Célérité II pendant 5 s.

Rempart : sous 30%% de santé, accorde Absorption II (8 points) et Résistance I pendant 6 s ; recharge de 60 s.

Tempête : les critiques et 15%% des coups directs lancent une étincelle à 3 dégâts sur un autre ennemi à 5 blocs ; recharge de 1 s.

Surcharge : chaque quatrième capacité ne coûte aucun mana et sa recharge est réduite de moitié.

Spectre : +5%% d'esquive ; après une esquive, le prochain coup dans les 3 s est un critique garanti.

Détonation : à l'élimination, inflige 4 dégâts magiques aux ennemis à 3 blocs ; sans explosions en chaîne, dégâts aux blocs ni aux alliés.

Contagion : à l'élimination, propage le poison, la lenteur, le Wither et le feu de la victime à 2 ennemis à 4 blocs.

Sanctuaire : toutes les 5 s, vous rend 2 points de santé, à vous et aux alliés à 8 blocs.

Fortune : à l'élimination, 25%% de chance d'un tirage de butin supplémentaire ; les élites ont aussi 10%% de chance de lâcher une émeraude.

Légion : +1 serviteur maximal ; vos serviteurs vous soignent de 10%% de leurs dégâts.

Dans le chapitre Voies du grimoire, cliquez sur un rôle pour voir ses trois voies avec leurs icônes, niveaux et pierre angulaire.""",
    """Jede Rolle besitzt drei Pfade: A, B und C. Mit dem ersten Rang wählst du EINEN und sperrst die beiden anderen. Setze den Baum zurück, um den Pfad zu wechseln.

In J öffnet «Pfade» die vollständige Pfadansicht der gewählten Rolle: A/B/C-Reiter, Stufen, Voraussetzungen und Wahlbestätigung. S1–S3 stehen auch im Baumraster.

SIEBEN STUFEN (Standardlevel):
S1: 10; S2: 14; S3: 20; S4: 26.
S5: Level 32, Verzweigung S5x/S5y: Du darfst nur EINEN Zweig erlernen.
S6: Level 40; benötigt einen der S5-Zweige und wiederholt S4 mit Stärke ×1.5.
S7: Schlüsselstein, Level 50, ein Rang; benötigt S6.
S1–S6 erlauben drei Ränge, die jeweils fünf weitere Level benötigen. Jeder Rang kostet einen Punkt.

SCHLÜSSELSTEINE: Jeder Pfad hat eine dieser zehn Vorlagen. S7 aktiviert sie für die Haupt- oder Nebenrolle mit HUD-Anzeige. Folgende Standardwerte kann der Server ändern:

Blutbad: Heilt bei Tötung 10%% des maximalen Lebens und gewährt Eile II für 5 s.

Bollwerk: Unter 30%% Leben gibt es Absorption II (8 Punkte) und Resistenz I für 6 s; 60 s Abklingzeit.

Sturm: Kritische Treffer und 15%% der direkten Treffer senden einen Funken mit 3 Schaden zu einem weiteren Feind in 5 Blöcken; 1 s Abklingzeit.

Überladung: Jede vierte Fähigkeit kostet kein Mana und hat halbierte normale Abklingzeit.

Gespenst: +5%% Ausweichen; nach dem Ausweichen ist dein nächster Treffer innerhalb von 3 s garantiert kritisch.

Detonation: Bei Tötung 4 magischer Schaden gegen Feinde in 3 Blöcken; keine Kettenexplosionen, kein Block- oder Verbündetenschaden.

Ansteckung: Bei Tötung werden Gift, Langsamkeit, Ausdörrung und Feuer des Opfers auf 2 Feinde in 4 Blöcken übertragen.

Zuflucht: Heilt dich und Verbündete in 8 Blöcken alle 5 s um 2 Leben.

Glück: Bei Tötung 25%% Chance auf einen weiteren Beutewurf; Elitegegner lassen zudem mit 10%% Chance einen Smaragd fallen.

Legion: +1 maximaler Diener; deine Diener heilen dich um 10%% ihres verursachten Schadens.

Klicke im Kapitel Pfade des Grimoires auf eine Rolle, um ihre drei Pfade mit Symbolen, Stufen und Schlüsselstein zu sehen."""))

chapter('achievements', ('Conquistas', 'Succès', 'Fortschritte'), (
    """Abra os progressos do Minecraft e selecione a aba «Aptitudes». São 22 conquistas, concedidas automaticamente pelo servidor quando os requisitos são cumpridos. Passe o mouse sobre um progresso para ler o objetivo.

FOGUEIRA E PROGRESSÃO:
Descansar em uma Fogueira; atingir nível de alma 10; escolher uma classe; evoluir para Mestre e depois Definitivo; atingir nível 50 em uma habilidade por uso.

COMBATE E EQUIPAMENTO:
Executar uma finalização de combo; derrotar um chefe próprio e o Arauto do Eclipse. O golpe após uma sequência de cinco golpes realiza a finalização.

EVENTOS:
Concluir uma Névoa das Almas, uma Chuva de Brasas e um Eclipse; cada evento tem sua conquista. No Eclipse, chegar ao fim sem morrer.

GRUPOS E GUILDA:
Formar ou entrar em um grupo; resgatar o primeiro contrato; resgatar 10 contratos; atingir Mestre da Guilda (700 de reputação). Aceitar um contrato não conta como resgatá-lo.

TEMPLOS E BESTIÁRIO:
Abrir o Relicário de um templo com sua chave; usar um Vaso de vida; descobrir todas as criaturas do bestiário.

Ao entrar, o servidor verifica conquistas baseadas no estado salvo: classe, evolução, nível de alma, habilidades e contratos. Mundos antigos podem concedê-las sem repetir esse progresso. Conquistas de ação exigem realizar a ação; conquistas já concedidas não se duplicam.""",
    """Ouvrez les progrès de Minecraft et sélectionnez l'onglet «Aptitudes». Il contient 22 succès, accordés automatiquement par le serveur lorsque leurs conditions sont remplies. Survolez un progrès pour lire son objectif.

FEU ET PROGRESSION :
Se reposer à un feu de camp ; atteindre le niveau d'âme 10 ; choisir un rôle ; évoluer aux stades Maître puis Ultime ; atteindre le niveau 50 dans une compétence d'usage.

COMBAT ET ÉQUIPEMENT :
Réussir un coup final de combo ; vaincre un boss du mod et le Héraut de l'Éclipse. Le coup suivant une chaîne de cinq réalise le coup final.

ÉVÉNEMENTS :
Terminer une Brume des âmes, une Pluie de braises et une Éclipse ; chaque événement a son succès. Pour l'Éclipse, atteindre la fin sans mourir.

GROUPES ET GUILDE :
Former ou rejoindre un groupe ; réclamer un premier contrat ; en réclamer 10 ; atteindre Maître de guilde (700 de réputation). Accepter un contrat ne compte pas comme le réclamer.

TEMPLES ET BESTIAIRE :
Ouvrir le Reliquaire d'un temple avec sa clé ; utiliser un Vase de vie ; découvrir toutes les créatures du bestiaire.

À la connexion, le serveur vérifie les succès fondés sur l'état sauvegardé : rôle, évolution, niveau d'âme, compétences et contrats. Les anciens mondes peuvent les accorder sans refaire cette progression. Les succès d'action demandent l'action ; ceux déjà obtenus ne sont pas dupliqués.""",
    """Öffne die Minecraft-Fortschritte und wähle den Reiter «Aptitudes». Er enthält 22 Fortschritte, die der Server bei erfüllten Voraussetzungen automatisch vergibt. Fahre über einen Fortschritt, um sein Ziel zu lesen.

LEUCHTFEUER UND FORTSCHRITT:
An einem Leuchtfeuer rasten; Seelenstufe 10 erreichen; eine Rolle wählen; zum Meister und dann zu Ultimativ entwickeln; Stufe 50 in einer Nutzungsfertigkeit erreichen.

KAMPF UND AUSRÜSTUNG:
Komboabschluss ausführen; einen eigenen Mod-Boss und den Herold der Finsternis besiegen. Der Treffer nach einer Folge von fünf Treffern löst den Abschluss aus.

EREIGNISSE:
Seelennebel, Glutregen und Finsternis abschließen; jedes Ereignis hat einen eigenen Fortschritt. Bei der Finsternis das Ende ohne Tod erreichen.

GRUPPEN UND GILDE:
Eine Gruppe gründen oder beitreten; den ersten Auftrag abrechnen; 10 Aufträge abrechnen; Gildenmeister erreichen (700 Ruf). Annahme zählt nicht als Abrechnung.

TEMPEL UND BESTIARIUM:
Das Reliquiar eines Tempels mit seinem Schlüssel öffnen; ein Lebensgefäß benutzen; alle Kreaturen des Bestiariums entdecken.

Beim Beitritt prüft der Server Fortschritte anhand gespeicherter Daten: Rolle, Entwicklung, Seelenstufe, Fertigkeiten und Aufträge. Alte Welten können sie ohne erneutes Fortschreiten vergeben. Aktionsfortschritte erfordern die Aktion; bereits vergebene werden nicht verdoppelt."""))

chapter('eclipse', ('Eventos do mundo', 'Événements du monde', 'Weltereignisse'), (
    """Os eventos não seguem mais um calendário: os jogadores os iniciam no Mundo Superior e só pode haver um por vez. O Eclipse é convocado usando Damnorath ou o Astrolábio do Crepúsculo numa Fogueira (o Astrolábio, só operadores ou o líder do grupo); depois, por padrão, é preciso esperar 3 dias de jogo por outro. A Névoa das Almas começa ao aceitar o contrato “Convocar a Névoa das Almas” no Quadro de Contratos (10 dias de espera). A Chuva de Brasas começa ao acender um portal para o Nether (5 dias de espera). As horas abaixo contam a partir do início do evento.

ECLIPSE:
Penumbra, horas 0–3: céu vermelho e primeiras ondas.
Totalidade, horas 3–9: anel carmesim, cinzas, mais elites e campeões. Na hora 6, o Arauto chega perto de cada grupo de jogadores.
Recuo, horas 9–12: as ondas param.

As criaturas têm mais vida, dano e, por padrão, +4 de armadura. Podem vestir cota de malha na Penumbra, ferro na Totalidade e diamante se forem campeões. A Totalidade acrescenta mais 25%% de vida e dano, e esqueletos wither entram nas ondas. As criaturas se dissolvem ao fim do evento.

Elites, campeões e o Arauto deixam Fragmentos do Eclipse. O Arauto deixa o Núcleo do Eclipse, que melhora armas de evolução na Mesa da Guilda. Chegar ao fim sem morrer concede XP de classe e Combate.

NÉVOA DAS ALMAS (um dia inteiro por padrão): neblina cinza e só mortos-vivos: zumbis, esqueletos e variantes. Conforme o bioma, afogados e esqueletos pantanosos perto da água, zumbis-múmia em climas quentes ou errantes nos frios. Deixam Fragmentos de Alma; não aparecem phantoms.

CHUVA DE BRASAS (meio dia): meteoros pequenos, grandes e enormes, visíveis antes do impacto. Os maiores têm explosões mais fortes e mais saque. Não quebram blocos, mas podem causar dano. Deixam minerais e, às vezes, diamantes ou fragmentos de netherita; grandes e enormes também deixam magma por 30 s. Podem trazer cubos de magma, blazes, piglins brutos, hoglins e esqueletos wither.

Os valores dependem da configuração do servidor. Desative o céu vermelho nos ajustes do HUD (Shift + O).""",
    """Les événements ne suivent plus de calendrier : les joueurs les déclenchent à la Surface et un seul peut avoir lieu à la fois. L'Éclipse s'invoque en utilisant Damnorath ou l'Astrolabe du Crépuscule sur un Feu de camp (l'Astrolabe : opérateurs ou chef de groupe uniquement) ; ensuite, par défaut, il faut attendre 3 jours de jeu pour une autre. La Brume des âmes commence quand on accepte le contrat « Convoquer la Brume des âmes » au Tableau de contrats (10 jours d'attente). La Pluie de braises commence quand on allume un portail du Nether (5 jours d'attente). Les heures ci-dessous comptent depuis le début de l'événement.

ÉCLIPSE :
Pénombre, heures 0–3 : ciel rouge et premières vagues.
Totalité, heures 3–9 : anneau carmin, cendres, plus d'élites et de champions. À l'heure 6, le Héraut arrive près de chaque groupe de joueurs.
Retrait, heures 9–12 : les vagues s'arrêtent.

Les créatures ont plus de santé, de dégâts et, par défaut, +4 d'armure. Elles peuvent porter des mailles en Pénombre, du fer en Totalité et du diamant pour les champions. La Totalité ajoute encore 25%% de santé et de dégâts ; des wither squelettes rejoignent les vagues. Les créatures se dissolvent à la fin.

Élites, champions et Héraut lâchent des Fragments d'éclipse. Le Héraut donne le Noyau d'éclipse, qui améliore les armes d'évolution à la Table de guilde. Atteindre la fin sans mourir accorde de l'XP de rôle et de Combat.

BRUME DES ÂMES (une journée entière par défaut) : brouillard gris et seulement des morts-vivants : zombies, squelettes et variantes. Selon le biome, noyés et embourbés près de l'eau, zombies momifiés en climat chaud ou vagabonds en climat froid. Ils lâchent des Fragments d'âme ; aucun phantom n'apparaît.

PLUIE DE BRAISES (une demi-journée) : météores petits, grands et énormes, visibles avant l'impact. Les plus gros ont des explosions plus puissantes et plus de butin. Ils ne cassent pas les blocs mais peuvent blesser. Ils laissent des minerais, parfois des diamants ou fragments de netherite ; les grands et énormes laissent aussi du magma pendant 30 s. Ils peuvent amener cubes de magma, blazes, piglins barbares, hoglins et wither squelettes.

Les valeurs dépendent de la configuration du serveur. Désactivez le ciel rouge dans les réglages de l'ATH (Maj + O).""",
    """Ereignisse folgen keinem Kalender mehr: Spieler lösen sie in der Oberwelt aus, und es kann immer nur eines laufen. Die Finsternis wird mit Damnorath oder dem Astrolabium der Abenddämmerung an einem Leuchtfeuer beschworen (das Astrolabium nur von Operatoren oder der Gruppenleitung); danach gilt standardmäßig eine Wartezeit von 3 Spieltagen. Der Seelennebel beginnt, wenn man an der Auftragstafel den Auftrag „Seelennebel herbeirufen“ annimmt (10 Tage Wartezeit). Der Glutregen beginnt, wenn jemand ein Netherportal entzündet (5 Tage Wartezeit). Die Stunden unten zählen ab Beginn des Ereignisses.

FINSTERNIS:
Halbschatten, Stunde 0–3: Roter Himmel und erste Wellen.
Totalität, Stunde 3–9: Purpurring, Asche, mehr Elitegegner und Champions. In Stunde 6 erscheint der Herold nahe jeder Spielergruppe.
Rückzug, Stunde 9–12: Die Wellen enden.

Kreaturen haben mehr Leben, Schaden und standardmäßig +4 Rüstung. Im Halbschatten können sie Kettenrüstung tragen, in der Totalität Eisen und als Champions Diamant. Die Totalität fügt weitere 25%% Leben und Schaden hinzu; Witherskelette verstärken die Wellen. Am Ende lösen sich die Kreaturen auf.

Elitegegner, Champions und Herold lassen Finsternissplitter fallen. Der Herold gibt den Finsterniskern, der Entwicklungswaffen am Gildentisch verbessert. Wer das Ende ohne Tod erreicht, erhält Rollen- und Nahkampf-EP.

SEELENNEBEL (standardmäßig ein ganzer Tag): Grauer Nebel und nur Untote: Zombies, Skelette und Varianten. Je nach Biom Ertrunkene und Sumpfskelette am Wasser, Wüstenzombies in warmem oder Eiswanderer in kaltem Klima. Sie lassen Seelensplitter fallen; keine Phantome erscheinen.

GLUTREGEN (ein halber Tag): Kleine, große und riesige Meteore, vor dem Einschlag sichtbar. Größere Meteore haben stärkere Explosionen und mehr Beute. Sie zerstören keine Blöcke, können aber Schaden zufügen. Sie hinterlassen Erze, teils Diamanten oder Netheritplatten; große und riesige auch Magma für 30 s. Magmawürfel, Lohen, Piglin-Barbaren, Hoglins und Witherskelette können erscheinen.

Die Werte hängen von der Serverkonfiguration ab. Den roten Himmel kannst du in den HUD-Einstellungen ausschalten (Umschalt + O)."""))

chapter('contracts', ('Contratos da guilda', 'Contrats de guilde', 'Gildenaufträge'), (
    """Coloque e use um QUADRO DE CONTRATOS. A cada dia do Minecraft há 3 contratos fixos para você (fechar e reabrir não os muda); a primeira oferta sempre é da maior dificuldade disponível.

Você pode manter 2 contratos de uma vez (3 a partir de Veterano). Cada oferta só pode ser aceita uma vez por dia. Contratos em andamento não expiram.

TIPOS: Caça (abates do grupo também contam), Entrega (tudo de uma vez, do inventário), Pesca, Encantamento, Ofício (XP de habilidade), Forja (na Mesa da Guilda), Evento (sobreviver a Eclipse, Névoa das Almas ou Chuva de Brasas), Chefe (só Lendário; o grupo também conta), Caça no Nether e Criaturas novas (criaturas do mod; as duas contam para o grupo), Expedição (complete uma expedição de Ameaça), Convocar a Névoa das Almas (aceitá-lo inicia a Névoa; sobreviver a ela o cumpre) e Acampamento (derrote o capitão; o grupo também conta). Entrega de sobra (Difícil ou superior): entregue 1 núcleo de chefe, Emblema de Maestria, Modelo de ascensão, Vale de Arsenal ou Crânio do Grande Ossuário; paga sempre 10 esmeraldas e 6 Fragmentos de Alma, além da XP de classe e da reputação normais.

DIFICULDADE: aumenta com a reputação (Aprendiz → Oficial 100 → Veterano 300 → Mestre 700). Com a classe principal em Mestre, aparecem contratos Elite; em Definitivo, Lendários.

RECOMPENSAS: esmeraldas, XP de classe principal, reputação e, nos mais difíceis, Fragmentos de Alma, Vales de Arsenal ou Emblemas de Maestria.""",
    """Placez un TABLEAU DE CONTRATS et utilisez-le. Chaque jour de Minecraft propose 3 contrats fixes pour vous (fermer puis rouvrir ne les change pas) ; la première offre est toujours de votre difficulté la plus élevée.

Vous pouvez garder 2 contrats simultanés (3 dès Vétéran). Chaque offre ne s'accepte qu'une fois par jour. Les contrats en cours n'expirent pas.

TYPES : Chasse (les éliminations du groupe comptent aussi), Livraison (tout à la fois, depuis l'inventaire), Pêche, Enchantement, Métier (XP de compétence), Forge (à la Table de guilde), Événement (survivre à Éclipse, Brume des âmes ou Pluie de braises), Boss (Légendaire uniquement ; le groupe compte aussi), Chasse au Nether et Créatures nouvelles (créatures du mod ; les deux comptent pour le groupe), Expédition (terminer une expédition de Menace), Convoquer la Brume des âmes (l'accepter lance la Brume ; y survivre le remplit) et Camp (vaincre son capitaine ; le groupe compte aussi). Livraison d'un surplus (Difficile ou plus) : remettez 1 noyau de boss, Emblème de maîtrise, Gabarit d'ascension, Bon d'armurerie ou Crâne du Grand Ossuaire ; elle rapporte toujours 10 émeraudes et 6 Fragments d'âme, en plus de l'XP de rôle et de la réputation habituelles.

DIFFICULTÉ : augmente avec la réputation (Apprenti → Compagnon 100 → Vétéran 300 → Maître 700). Avec le rôle principal au stade Maître, les contrats Élite apparaissent ; au stade Ultime, les Légendaires.

RÉCOMPENSES : émeraudes, XP du rôle principal, réputation et, pour les plus difficiles, Fragments d'âme, Bons d'armurerie ou Emblèmes de maîtrise.""",
    """Stelle eine AUFTRAGSTAFEL auf und benutze sie. Jeder Minecraft-Tag bietet dir 3 feste Aufträge (Schließen und Öffnen ändern sie nicht); das erste Angebot hat immer deinen höchsten Schwierigkeitsgrad.

Du kannst gleichzeitig 2 Aufträge haben (3 ab Veteran). Jedes Angebot darf nur einmal pro Tag angenommen werden. Laufende Aufträge verfallen nicht.

ARTEN: Jagd (Gruppentötungen zählen mit), Lieferung (alles auf einmal aus dem Inventar), Angeln, Verzaubern, Beruf (Fertigkeits-EP), Schmieden (am Gildentisch), Ereignis (Finsternis, Seelennebel oder Glutregen überleben), Boss (nur Legendär; Gruppe zählt mit), Jagd im Nether und Neue Kreaturen (Kreaturen der Mod; beide zählen für die Gruppe), Expedition (eine Bedrohungsexpedition abschließen), Seelennebel herbeirufen (Annehmen startet den Nebel; Überleben erfüllt ihn) und Lager (seinen Hauptmann besiegen; Gruppe zählt mit). Abgabe von Überschuss (ab Schwer): Gib 1 Bosskern, Meisterschaftsemblem, Aufstiegsvorlage, Rüstkammergutschein oder Schädel des Großen Beinhauses ab; er bringt immer 10 Smaragde und 6 Seelensplitter, zusätzlich zu den normalen Rollen-EP und dem Ruf.

SCHWIERIGKEIT: Steigt mit dem Ruf (Lehrling → Geselle 100 → Veteran 300 → Meister 700). Mit der Hauptrolle als Meister erscheinen Eliteaufträge; als Ultimativ legendäre Aufträge.

BELOHNUNGEN: Smaragde, Hauptrollen-EP, Ruf und bei schweren Aufträgen Seelensplitter, Rüstkammergutscheine oder Meisterschaftsembleme."""))

chapter('alchemy', ('Alquimia', 'Alchimie', 'Alchemie'), (
    """Destile em um suporte de poções abastecido. As receitas abaixo vêm do jogo; passe o mouse sobre os frascos e clique nas pétalas para ver a extração.

Mana restaura energia; Frenesi acelera ataques; Véu protege contra criaturas de eventos; Vigor regenera e alimenta.

Um Herborista principal ou secundário em 8 blocos destila 50% mais rápido e prolonga os efeitos em 50%. Abrir o suporte permite afastar-se até 32 blocos, conectado no mesmo mundo. As doses não somam potência.

Só um Herborista recebe XP por lote: quem abriu o suporte tem prioridade, depois o mais próximo. Os três primeiros dão 4 XP base; lotes repetidos em cinco minutos reduzem a XP até zero. Retirar frascos ou reabrir nunca paga novamente. Criativo e espectador não se qualificam. Esses valores são configuráveis.""",
    """Brassez dans un alambic alimenté. Les recettes ci-dessous viennent du jeu ; survolez les fioles et cliquez sur les pétales pour voir leur extraction.

Mana restaure l'énergie ; Frénésie accélère les attaques ; Voile protège des créatures d'événement ; Vigueur régénère et nourrit.

Un Herboriste principal ou secondaire à 8 blocs brasse 50% plus vite et prolonge les effets de 50%. Ouvrir l'alambic lui permet de s'éloigner jusqu'à 32 blocs en restant connecté dans ce monde. Les doses n'ajoutent pas de puissance.

Un seul Herboriste gagne de l'XP par lot : priorité à celui qui a ouvert l'alambic, puis au plus proche. Les trois premiers donnent 4 XP de base ; répéter des lots en cinq minutes réduit l'XP jusqu'à zéro. Prendre les fioles ou rouvrir ne récompense jamais une seconde fois. Créatif et spectateur sont exclus. Ces valeurs sont configurables.""",
    """Braue an einem mit Brennstoff versorgten Braustand. Die Rezepte unten stammen aus dem Spiel; fahre über Flaschen und klicke die Blütenblätter an, um deren Gewinnung zu sehen.

Mana stellt Energie wieder her; Raserei beschleunigt Angriffe; Schleier schützt vor Ereigniskreaturen; Waldkraft regeneriert und sättigt.

Ein Kräuterkundiger als Haupt- oder Nebenrolle in 8 Blöcken braut 50% schneller und verlängert Effekte um 50%. Nach dem Öffnen darf er bis zu 32 Blöcke entfernt sein, solange er in dieser Welt verbunden bleibt. Dosen erhöhen nicht die Stärke.

Nur ein Kräuterkundiger erhält EP pro Braugang: Vorrang hat der Öffner, dann der Nächste. Die ersten drei geben 4 Basis-EP; Wiederholungen innerhalb von fünf Minuten senken sie auf null. Flaschen entnehmen oder erneut öffnen vergibt nie erneut EP. Kreativ- und Zuschauermodus sind ausgeschlossen. Diese Werte sind einstellbar."""))

# v47: las cifras antiguas de daño se conservan; cambia la presión de las oleadas.
for locale, extra in zip(LOCALES, (
    '\n\nASSALTO: por padrão, 4 criaturas por jogador na Penumbra e 8 na Totalidade, a cada 30 s. Se houver espaço e orçamento, cada onda começa com uma elite; na Totalidade, também um campeão. Probabilidade zero desativa a garantia correspondente. As unidades de elite usam zumbis ou esqueletos com armadura completa; campeões vestem diamante. O equipamento não é deixado ao morrer. Limites: 12 criaturas por jogador próximo, 24 por zona e 128 carregadas no mundo, incluindo Arautos; estes podem substituir uma unidade comum no limite. Valores configuráveis.',
    '\n\nASSAUT : par défaut, 4 créatures par joueur en Pénombre et 8 en Totalité, toutes les 30 s. Si la place et le budget le permettent, chaque vague commence par un élite ; en Totalité, aussi un champion. Une probabilité nulle désactive la garantie correspondante. Les unités élites sont des zombies ou squelettes en armure complète ; les champions portent du diamant. Leur équipement ne tombe pas à la mort. Limites : 12 créatures par joueur proche, 24 par zone et 128 chargées dans le monde, Hérauts compris ; ceux-ci peuvent remplacer une unité ordinaire à la limite. Valeurs configurables.',
    '\n\nANGRIFF: Standardmäßig 4 Kreaturen pro Spieler im Halbschatten und 8 in der Totalität, alle 30 s. Bei genug Platz und Budget beginnt jede Welle mit einem Elitegegner; in der Totalität auch mit einem Champion. Chance null deaktiviert die jeweilige Garantie. Eliteeinheiten sind Zombies oder Skelette mit vollständiger Rüstung; Champions tragen Diamant. Ihre Ausrüstung fällt beim Tod nicht ab. Grenzen: 12 Kreaturen je nahem Spieler, 24 pro Gebiet und 128 geladene weltweit, einschließlich Herolden; diese können am Limit eine gewöhnliche Einheit ersetzen. Werte sind einstellbar.',
), strict=True):
    TRANSLATIONS[locale]['guide.aptitudes.eclipse.body'] += extra
