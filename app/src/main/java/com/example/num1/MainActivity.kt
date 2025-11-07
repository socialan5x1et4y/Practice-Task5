package com.example.num1

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.num1.ui.theme.Num1Theme
import kotlinx.coroutines.launch

// ---------------------- DATA ----------------------
data class Follower(val id: Int, val name: String, val avatar: Int)

// ---------------------- VIEWMODEL ----------------------
class ProfileViewModel : ViewModel() {
    var name = mutableStateOf("Dimash D.")
    var bio = mutableStateOf("Computer Science 3rd year student")
    var followers = mutableStateOf(1487)
    var isFollowingMain = mutableStateOf(false)

    var followersList = mutableStateOf(
        listOf(
            Follower(1, "Nietzsche", R.drawable.niet),
            Follower(2, "Sartre", R.drawable.sartre),
            Follower(3, "Camus", R.drawable.camus)
        )
    )

    var followingSet = mutableStateOf(setOf<Int>())

    fun toggleMainFollow() {
        if (isFollowingMain.value) {
            isFollowingMain.value = false
            followers.value -= 1
        } else {
            isFollowingMain.value = true
            followers.value += 1
        }
    }

    fun toggleFollower(id: Int) {
        val set = followingSet.value.toMutableSet()
        if (set.contains(id)) set.remove(id) else set.add(id)
        followingSet.value = set
    }

    fun removeFollower(f: Follower) {
        followersList.value = followersList.value - f
    }

    fun restoreFollower(f: Follower) {
        followersList.value = followersList.value + f
    }
}

// ---------------------- ACTIVITY ----------------------
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Num1Theme {
                AppNavigation()
            }
        }
    }
}

// ---------------------- NAVIGATION ----------------------
@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val sharedViewModel: ProfileViewModel = viewModel()

    Scaffold { padding ->
        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier.padding(padding)
        ) {
            composable("home") { HomeScreen(navController, sharedViewModel) }
            composable("profile") { ProfileScreen(navController, sharedViewModel) }
            composable("editProfile") { EditProfileScreen(navController, sharedViewModel) }
        }
    }
}

// ---------------------- HOME ----------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(navController: NavHostController, viewModel: ProfileViewModel) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Home") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Welcome back, ${viewModel.name.value}!", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(20.dp))
            Button(onClick = { navController.navigate("profile") }) {
                Text("Go to Profile")
            }
        }
    }
}

// ---------------------- PROFILE ----------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(navController: NavHostController, viewModel: ProfileViewModel) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val buttonColor by animateColorAsState(
        targetValue = if (viewModel.isFollowingMain.value)
            MaterialTheme.colorScheme.secondary
        else MaterialTheme.colorScheme.primary, label = ""
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Profile") },
                actions = {
                    IconButton(onClick = { navController.navigate("editProfile") }) {
                        Icon(imageVector = Icons.Default.Edit, contentDescription = "Edit")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(10) { index ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Image(
                            painter = painterResource(id = R.drawable.profile),
                            contentDescription = "Story $index",
                            modifier = Modifier
                                .size(70.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
                        )
                        Text("Story $index", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            Card(
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                                    MaterialTheme.colorScheme.secondary.copy(alpha = 0.1f)
                                )
                            )
                        )
                        .padding(24.dp)
                ) {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.profile),
                            contentDescription = "Profile picture",
                            modifier = Modifier
                                .size(120.dp)
                                .clip(CircleShape)
                        )
                    }

                    Spacer(Modifier.height(12.dp))
                    Text(viewModel.name.value, style = MaterialTheme.typography.headlineSmall)
                    Text(viewModel.bio.value, style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(20.dp))
                    Text("Followers: ${viewModel.followers.value}")

                    Button(
                        onClick = {
                            viewModel.toggleMainFollow()
                            val msg = if (viewModel.isFollowingMain.value)
                                "You followed ${viewModel.name.value}" else "Unfollowed"
                            scope.launch { snackbarHostState.showSnackbar(msg) }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = buttonColor),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.padding(top = 12.dp)
                    ) {
                        Text(if (viewModel.isFollowingMain.value) "Unfollow" else "Follow")
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(viewModel.followersList.value, key = { it.id }) { follower ->
                    val dismissState = rememberSwipeToDismissBoxState(
                        confirmValueChange = { value ->
                            if (value == SwipeToDismissBoxValue.EndToStart) {
                                viewModel.removeFollower(follower)
                                scope.launch {
                                    val res = snackbarHostState.showSnackbar(
                                        message = "Removed ${follower.name}",
                                        actionLabel = "Undo"
                                    )
                                    if (res == SnackbarResult.ActionPerformed) {
                                        viewModel.restoreFollower(follower)
                                    }
                                }
                            }
                            true
                        }
                    )

                    SwipeToDismissBox(
                        state = dismissState,
                        backgroundContent = {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(MaterialTheme.colorScheme.errorContainer)
                                    .padding(horizontal = 20.dp),
                                contentAlignment = Alignment.CenterEnd
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Delete",
                                    tint = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                        },
                        content = {
                            FollowerItem(
                                follower = follower,
                                isFollowing = viewModel.followingSet.value.contains(follower.id),
                                onFollowClick = {
                                    viewModel.toggleFollower(follower.id)
                                    val msg =
                                        if (viewModel.followingSet.value.contains(follower.id))
                                            "You followed ${follower.name}"
                                        else "Unfollowed ${follower.name}"
                                    scope.launch { snackbarHostState.showSnackbar(msg) }
                                }
                            )
                        }
                    )
                }
            }
        }
    }
}

// ---------------------- EDIT PROFILE ----------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(navController: NavHostController, viewModel: ProfileViewModel) {
    var name by remember { viewModel.name }
    var bio by remember { viewModel.bio }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Edit Profile") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(24.dp)
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Name") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(16.dp))

            OutlinedTextField(
                value = bio,
                onValueChange = { bio = it },
                label = { Text("Bio") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(24.dp))

            Button(
                onClick = { navController.popBackStack() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Save Changes")
            }
        }
    }
}

// ---------------------- FOLLOWER ITEM ----------------------
@Composable
fun FollowerItem(
    follower: Follower,
    isFollowing: Boolean,
    onFollowClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(id = follower.avatar),
                    contentDescription = follower.name,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(follower.name, style = MaterialTheme.typography.bodyLarge)
            }

            Button(
                onClick = onFollowClick,
                shape = RoundedCornerShape(16.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isFollowing)
                        MaterialTheme.colorScheme.secondary
                    else
                        MaterialTheme.colorScheme.primary
                )
            ) {
                Text(if (isFollowing) "Unfollow" else "Follow")
            }
        }
    }
}

// ---------------------- PREVIEW ----------------------
@Preview(showSystemUi = true)
@Composable
fun PreviewMain() {
    Num1Theme { AppNavigation() }
}
