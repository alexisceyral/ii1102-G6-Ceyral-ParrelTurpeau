# Journal des contributions de l'IA

Chaque contribution d'un assistant IA est tracée ici (charte « IA collaboratrice », section 3.3).
Les colonnes « Gardé » et « Rejeté / corrigé » sont remplies par le binôme après la revue de la PR.

| Date | Issue / PR | Outil | Demande faite à l'IA | Gardé | Rejeté / corrigé (pourquoi) |
|-------|------------|-------|----------------------|-------|-----------------------------|
| 27/11 | – / branche `mainclaude` | Claude Code | Ajouter dans chaque classe les méthodes CRUD (ajouter, chercher, modifier, supprimer) [IA autorisée] | *Accepté* | Premier essai (commit f38abdd) annulé par l'IA elle-même (commit 13043e3) : il réécrivait des zones [Humain] (modèle du domaine, obtenirInfos, obtenirRole). CRUD refait sans toucher au code humain. 2-ème commit accepté après review des 2 humains |
| 29/11 | – / branche `mainclaude` | Claude Code | debug des méthodes CRUD[IA autorisée] | *Refusé puis corrigé* | Tentative catstrophique de claude qui apportait plus de bug qu'il n'en fixait. Refusé à l'unanimité|
| 29/11 | – / branche `mainclaude` | Claude Code | debug des méthodes CRUD[IA autorisée] | *Corrigé puis Accepté* | Debug reussi cette fois sans rajouter de bug. Accepté à l'unanimité|
| 05/12 | – / branche `main` | Claude  | Aide pour le Commit api/dependency/Json file [IA Assist] | *Accepté* |Claude à assisté dans la création de la partie api et json notamment pour repérer les problèmes et les erreurs.commit fait après review des 2 humains |
| 07/12 | – / branche `main` | ChatGPT  | Aide pour le Commit test Junit [ia assisted] | *Accepté* |ChatGPT à assisté dans la création de la partie test et dans la résolution d'erreur diverse.commit fait après review des 2 humains |
| 07/12 | – / branche `main` | ChatGPT  | Aide pour le Commit test Junit debug / Mockito [ia assisted]| *Accepté* |ChatGPT à assisté dans la création de la partie test et dans la résolution d'erreur diverse.commit fait après review des 2 humains |
| 07/12 | – / branche `main` | ChatGPT  | Aide pour le passage a JDK21 [ia assisted]| *Accepté* |Chatgpt nous à guidé pour changer la version de JDK car la notre était incompatible avec Mockito|
