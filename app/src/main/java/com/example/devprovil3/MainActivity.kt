package com.example.devprofil3

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.devprofil3.ui.theme.DevProfil3Theme
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DevProfil3Theme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    ProfileContainer(
                        onContactClick = {},
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Données locales
// ---------------------------------------------------------------------------
data class ProjetUi(
    val id: Int,
    val titre: String,
    val description: String,
    val technologies: String
)

data class ProfilUi(
    val nom: String,
    val role: String,
    val description: String,
    val competences: List<String>,
    val projets: List<ProjetUi>,
    val email: String,
    val localisation: String,
    val disponibilite: String,
    val disponible: Boolean,
    val texteBouton: String
)

fun sampleProfil(): ProfilUi {
    return ProfilUi(
        nom = "Maxime Salins",
        role = "Étudiant développeur",
        description = "Étudiant en informatique, à l'aise en PHP, " +
                "qui découvre le développement Android avec Jetpack Compose.",
        competences = listOf("PHP", "Kotlin", "Jetpack Compose", "Python", "Git", "Docker"),
        projets = listOf(
            ProjetUi(
                id = 1,
                titre = "DevProfil",
                description = "Première fiche de profil développeur avec composables réutilisables.",
                technologies = "Kotlin · Jetpack Compose"
            ),
            ProjetUi(
                id = 2,
                titre = "Boutique de chocolat",
                description = "Site de boutique en PHP natif, conteneurisé avec Docker.",
                technologies = "PHP · Docker · GitLab"
            ),
            ProjetUi(
                id = 3,
                titre = "Classification WDBC",
                description = "Prédiction du cancer du sein avec un réseau de neurones en NumPy.",
                technologies = "Python · NumPy · Colab"
            ),
            ProjetUi(
                id = 4,
                titre = "Menu latéral Symfony",
                description = "Menu de navigation dynamique piloté par les routes Symfony.",
                technologies = "Symfony · Twig · Stimulus"
            ),
            ProjetUi(
                id = 5,
                titre = "DevProfil2",
                description = "Suite du projet profil développeur avec composables réutilisables.",
                technologies = "Kotlin · Jetpack Compose"
            )
        ),
        email = "maxime.salins@gmail.com",
        localisation = "France",
        disponibilite = "Disponible pour un stage",
        disponible = true,
        texteBouton = "Contacter"
    )
}

// ---------------------------------------------------------------------------
// État UI
// ---------------------------------------------------------------------------
data class ProfileUiState(
    val profil: ProfilUi,
    val projects: List<ProjetUi> = emptyList(),
    val searchQuery: String = "",
    val showOnlyFavorites: Boolean = false,
    val favoriteProjectIds: List<Int> = emptyList()
)

// ---------------------------------------------------------------------------
// ViewModel : détient l'état, aucune dépendance à Compose
// ---------------------------------------------------------------------------
class ProfileViewModel : ViewModel() {
    private val profil: ProfilUi = sampleProfil()
    private val allProjects: List<ProjetUi> = profil.projets

    // État modifiable : privé
    private val _uiState = MutableStateFlow(
        ProfileUiState(
            profil = profil,
            projects = allProjects
        )
    )

    // État public en lecture seule : observé par l'interface
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    private fun filterProjects(
        projets: List<ProjetUi>,
        searchQuery: String,
        showOnlyFavorites: Boolean,
        favoriteProjectIds: List<Int>
    ): List<ProjetUi> {
        return projets.filter { projet ->
            val matchesSearch =
                projet.titre.contains(searchQuery, ignoreCase = true) ||
                        projet.technologies.contains(searchQuery, ignoreCase = true) ||
                        projet.description.contains(searchQuery, ignoreCase = true)
            val matchesFavorites =
                !showOnlyFavorites || favoriteProjectIds.contains(projet.id)
            matchesSearch && matchesFavorites
        }
    }

    // Recalcule la liste affichée à partir de tous les critères de l'état
    private fun refresh(state: ProfileUiState): ProfileUiState {
        return state.copy(
            projects = filterProjects(
                projets = allProjects,
                searchQuery = state.searchQuery,
                showOnlyFavorites = state.showOnlyFavorites,
                favoriteProjectIds = state.favoriteProjectIds
            )
        )
    }

    fun onSearchQueryChange(newValue: String) {
        _uiState.update { current ->
            refresh(current.copy(searchQuery = newValue))
        }
    }

    fun onToggleFavoriteFilter() {
        _uiState.update { current ->
            refresh(current.copy(showOnlyFavorites = !current.showOnlyFavorites))
        }
    }

    fun onFavoriteClick(projectId: Int) {
        _uiState.update { current ->
            val newFavoriteIds =
                if (current.favoriteProjectIds.contains(projectId)) {
                    current.favoriteProjectIds - projectId
                } else {
                    current.favoriteProjectIds + projectId
                }
            refresh(current.copy(favoriteProjectIds = newFavoriteIds))
        }
    }

    fun libelleNombreProjets(nombre: Int): String {
        return if (nombre <= 1) "$nombre projet affiché" else "$nombre projets affichés"
    }
}

// ---------------------------------------------------------------------------
// Container : connecte le ViewModel à Compose
// ---------------------------------------------------------------------------
@Composable
fun ProfileContainer(
    onContactClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ProfileViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    ProfileScreen(
        profil = uiState.profil,
        projects = uiState.projects,
        projectCountLabel = viewModel.libelleNombreProjets(uiState.projects.size),
        searchQuery = uiState.searchQuery,
        onSearchQueryChange = viewModel::onSearchQueryChange,
        showOnlyFavorites = uiState.showOnlyFavorites,
        onToggleFavoriteFilter = viewModel::onToggleFavoriteFilter,
        favoriteProjectIds = uiState.favoriteProjectIds,
        onFavoriteClick = viewModel::onFavoriteClick,
        onContactClick = onContactClick,
        modifier = modifier
    )
}

// ---------------------------------------------------------------------------
// Écran stateless : reçoit les valeurs et les callbacks
// ---------------------------------------------------------------------------
@Composable
fun ProfileScreen(
    profil: ProfilUi,
    projects: List<ProjetUi>,
    projectCountLabel: String,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    showOnlyFavorites: Boolean,
    onToggleFavoriteFilter: () -> Unit,
    favoriteProjectIds: List<Int>,
    onFavoriteClick: (Int) -> Unit,
    onContactClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        ProfilHeader(
            nom = profil.nom,
            role = profil.role,
            disponible = profil.disponible
        )
        ProfilDescription(description = profil.description)
        SectionTitle(titre = "Compétences")
        CompetencesRow(competences = profil.competences)
        SectionTitle(titre = "Projets")
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            label = { Text(text = "Rechercher un projet") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Recherche"
                )
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        ProjectCountBar(
            projectCountLabel = projectCountLabel,
            showOnlyFavorites = showOnlyFavorites,
            onToggleFavoriteFilter = onToggleFavoriteFilter
        )
        ProjectList(
            projects = projects,
            favoriteProjectIds = favoriteProjectIds,
            onFavoriteClick = onFavoriteClick,
            modifier = Modifier.weight(1f)
        )
        ContactSection(
            email = profil.email,
            localisation = profil.localisation,
            disponibilite = profil.disponibilite
        )
        ContactButton(
            texte = profil.texteBouton,
            onClick = onContactClick
        )
    }
}

// ---------------------------------------------------------------------------
// État LOCAL : afficher / masquer les informations de contact
// ---------------------------------------------------------------------------
@Composable
fun ContactSection(
    email: String,
    localisation: String,
    disponibilite: String,
    modifier: Modifier = Modifier
) {
    // Détail purement visuel, utile à ce seul composable : il reste local
    var contactVisible by rememberSaveable { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxWidth()) {
        OutlinedButton(
            onClick = { contactVisible = !contactVisible },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = if (contactVisible) {
                    "Masquer les informations de contact"
                } else {
                    "Afficher les informations de contact"
                }
            )
        }
        if (contactVisible) {
            Spacer(modifier = Modifier.height(8.dp))
            ContactZone(
                email = email,
                localisation = localisation,
                disponibilite = disponibilite
            )
        }
    }
}

// ---------------------------------------------------------------------------
// Composants réutilisables
// ---------------------------------------------------------------------------
@Composable
fun ProfilHeader(
    nom: String,
    role: String,
    disponible: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AvatarAvecBadge(
                nom = nom,
                disponible = disponible
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = nom,
                    style = MaterialTheme.typography.headlineMedium
                )
                Text(
                    text = role,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
fun AvatarAvecBadge(
    nom: String,
    disponible: Boolean,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.size(88.dp)) {
        Image(
            painter = painterResource(id = android.R.drawable.ic_menu_gallery),
            contentDescription = "Avatar de $nom",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(80.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .align(Alignment.TopStart)
        )
        if (disponible) {
            Surface(
                modifier = Modifier.align(Alignment.BottomEnd),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface
            ) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "Disponible",
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier
                        .padding(2.dp)
                        .size(24.dp)
                )
            }
        }
    }
}

@Composable
fun CompetencesRow(
    competences: List<String>,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(competences) { competence ->
            TechnologyChip(label = competence)
        }
    }
}

@Composable
fun TechnologyChip(
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            style = MaterialTheme.typography.labelLarge
        )
    }
}

@Composable
fun ProjectCard(
    projet: ProjetUi,
    isFavorite: Boolean,
    onFavoriteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(modifier = Modifier.padding(start = 12.dp, top = 4.dp, end = 4.dp, bottom = 12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = projet.titre,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = projet.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(onClick = onFavoriteClick) {
                    Icon(
                        imageVector = if (isFavorite) {
                            Icons.Default.Favorite
                        } else {
                            Icons.Default.FavoriteBorder
                        },
                        contentDescription = if (isFavorite) {
                            "Retirer des favoris"
                        } else {
                            "Ajouter aux favoris"
                        },
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = "Technologies",
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = projet.technologies,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 8.dp)
                )
            }
        }
    }
}

@Composable
fun ContactZone(
    email: String,
    localisation: String,
    disponibilite: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            ContactField(
                label = "E-mail",
                value = email,
                icon = Icons.Default.Email
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                ContactInfo(
                    icon = Icons.Default.LocationOn,
                    texte = localisation,
                    modifier = Modifier.weight(1f)
                )
                ContactInfo(
                    icon = Icons.Default.CheckCircle,
                    texte = disponibilite,
                    modifier = Modifier.weight(2f)
                )
            }
        }
    }
}

@Composable
fun ContactInfo(
    icon: ImageVector,
    texte: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = texte,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier
                .weight(1f)
                .padding(start = 6.dp)
        )
    }
}

@Composable
fun ContactField(
    label: String,
    value: String,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = {},
        readOnly = true,
        singleLine = true,
        label = { Text(text = label) },
        leadingIcon = {
            Icon(
                imageVector = icon,
                contentDescription = label
            )
        },
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
fun ProfilDescription(
    description: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceVariant,
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
    ) {
        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(12.dp)
        )
    }
}

@Composable
fun ProjectCountBar(
    projectCountLabel: String,
    showOnlyFavorites: Boolean,
    onToggleFavoriteFilter: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = projectCountLabel,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )
        OutlinedButton(onClick = onToggleFavoriteFilter) {
            Text(
                text = if (showOnlyFavorites) "Tous les projets" else "Favoris uniquement"
            )
        }
    }
}

@Composable
fun ProjectList(
    projects: List<ProjetUi>,
    favoriteProjectIds: List<Int>,
    onFavoriteClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (projects.isEmpty()) {
            item {
                Text(
                    text = "Aucun projet ne correspond à votre recherche.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
        items(
            items = projects,
            key = { projet -> projet.id }
        ) { projet ->
            ProjectCard(
                projet = projet,
                isFavorite = favoriteProjectIds.contains(projet.id),
                onFavoriteClick = { onFavoriteClick(projet.id) }
            )
        }
    }
}

@Composable
fun ContactButton(
    texte: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        modifier = modifier.fillMaxWidth()
    ) {
        Text(text = texte)
    }
}

@Composable
fun SectionTitle(
    titre: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = titre,
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = modifier
    )
}

// ---------------------------------------------------------------------------
// Previews : elles utilisent directement l'écran stateless, jamais le ViewModel
// ---------------------------------------------------------------------------
@Preview(
    showBackground = true,
    device = "spec:width=411dp,height=891dp",
    name = "Recherche vide - aucun favori"
)
@Composable
fun ProfileScreenDefaultPreview() {
    val profil = sampleProfil()
    DevProfil3Theme(darkTheme = false) {
        ProfileScreen(
            profil = profil,
            projects = profil.projets,
            projectCountLabel = "5 projets affichés",
            searchQuery = "",
            onSearchQueryChange = {},
            showOnlyFavorites = false,
            onToggleFavoriteFilter = {},
            favoriteProjectIds = emptyList(),
            onFavoriteClick = {},
            onContactClick = {}
        )
    }
}

@Preview(
    showBackground = true,
    device = "spec:width=411dp,height=891dp",
    name = "Recherche active - favoris uniquement"
)
@Composable
fun ProfileScreenFavoritesPreview() {
    val profil = sampleProfil()
    val favoris = listOf(1, 5)
    DevProfil3Theme(darkTheme = false) {
        ProfileScreen(
            profil = profil,
            projects = listOf(profil.projets[0], profil.projets[4]),
            projectCountLabel = "2 projets affichés",
            searchQuery = "DevProfil",
            onSearchQueryChange = {},
            showOnlyFavorites = true,
            onToggleFavoriteFilter = {},
            favoriteProjectIds = favoris,
            onFavoriteClick = {},
            onContactClick = {}
        )
    }
}

@Preview(
    showBackground = true,
    device = "spec:width=411dp,height=891dp",
    name = "Thème sombre - favoris"
)
@Composable
fun ProfileScreenDarkPreview() {
    val profil = sampleProfil()
    DevProfil3Theme(darkTheme = true) {
        ProfileScreen(
            profil = profil,
            projects = profil.projets,
            projectCountLabel = "5 projets affichés",
            searchQuery = "",
            onSearchQueryChange = {},
            showOnlyFavorites = false,
            onToggleFavoriteFilter = {},
            favoriteProjectIds = listOf(2, 3, 5),
            onFavoriteClick = {},
            onContactClick = {}
        )
    }
}