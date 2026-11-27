# Profil développeur interactif (Jetpack Compose)

## Description

Application Android qui présente le profil d'un développeur sous forme de petit portfolio
interactif. L'utilisateur peut maintenant :

- rechercher un projet par titre, technologie ou description ;
- ajouter ou retirer un projet des favoris (icône cœur) ;
- n'afficher que les projets favoris, ou tous les projets ;
- voir le nombre de projets affichés (« 4 projets affichés », « 1 projet affiché ») ;
- afficher ou masquer les informations de contact.

Les données restent locales (écrites en dur dans le code Kotlin).

## États gérés par l'application

Dans `ProfileUiState`, géré par le ViewModel :

- `profil` : les informations du développeur ;
- `searchQuery` : le texte de recherche ;
- `showOnlyFavorites` : le filtre « favoris uniquement » ;
- `favoriteProjectIds` : les identifiants des projets favoris ;
- `projects` : la liste de projets affichée, recalculée à chaque changement.

## État local

J'ai gardé dans un composable l'état `contactVisible` (afficher ou masquer les informations de
contact), dans `ContactSection`, avec `rememberSaveable`. C'est un détail purement visuel : il ne
change aucune donnée, aucun autre écran n'en a besoin et il n'influence ni la liste, ni la
recherche, ni les favoris. Il n'y a donc aucune raison de le mettre dans le ViewModel.
`rememberSaveable` permet de garder l'état lors d'une rotation de l'écran.

## State Hoisting

`ProfileScreen` est stateless : il ne stocke aucun état principal. Il reçoit toutes ses valeurs
en paramètres (`searchQuery`, `showOnlyFavorites`, `favoriteProjectIds`, `projects`…) et les
actions de l'utilisateur sous forme de callbacks (`onSearchQueryChange`,
`onToggleFavoriteFilter`, `onFavoriteClick`). Il ne décide pas comment l'état est stocké, ce qui
permet aussi de l'utiliser directement dans les previews avec des valeurs différentes.

## ViewModel

`ProfileViewModel` garde l'état principal de l'écran et contient les actions de l'utilisateur :
changer la recherche, activer ou désactiver le filtre favoris, ajouter ou retirer un favori. À
chaque action, il met à jour l'état et recalcule la liste des projets affichés. Il ne dépend
d'aucun composant Compose. L'état survit aussi à la rotation de l'écran.

## StateFlow

Le ViewModel garde un `MutableStateFlow` privé (`_uiState`) et expose un `StateFlow` public en
lecture seule (`uiState`). Quand l'utilisateur agit, l'écran appelle un callback, le ViewModel
modifie l'état avec `update`, et le `StateFlow` publie la nouvelle valeur. Dans
`ProfileContainer`, `collectAsState()` observe ce flux : Compose est averti du nouvel état et
redessine automatiquement les composables concernés.

## Organisation du code

- `ProfileUiState` : classe qui regroupe l'état de l'écran
- `ProfileViewModel` : gère l'état et les actions (recherche, favoris, filtre)
- `ProfileContainer` : récupère le ViewModel, collecte le StateFlow, transmet valeurs et callbacks à l'écran
- `ProfileScreen` : écran stateless, affiche l'état
- `ProjectCard` : carte d'un projet avec le bouton favori
- `ContactSection` : zone de contact avec l'état local `contactVisible`
- `ProfilHeader`, `AvatarAvecBadge`, `TechnologyChip`, `ContactZone` : petits composables réutilisables
- `ProjectCountBar` : affiche le compteur et le bouton du filtre favoris
- `ProjectList` : LazyColumn des projets, avec le message « aucun projet » si la liste est vide
- `ContactButton `: bouton d'action « Contacter »
- 3 previews qui appellent directement `ProfileScreen` : recherche vide sans favori, recherche
  active avec favoris uniquement, thème sombre

## Capture d'écran

![Rendu clair](screenshots/clair.png)
![Rendu sombre](screenshots/sombre.png)
![Favoris](screenshots/filtre-fav-search.png)