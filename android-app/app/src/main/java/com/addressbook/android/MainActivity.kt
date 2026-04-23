package com.addressbook.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val db = Room.databaseBuilder(
            applicationContext,
            ContactDatabase::class.java,
            "phonebook.db"
        ).build()

        setContent {
            MaterialTheme {
                PhoneBookApp(dao = db.contactDao())
            }
        }
    }
}

@Composable
fun PhoneBookApp(dao: ContactDao) {
    var loggedIn by remember { mutableStateOf(false) }

    if (!loggedIn) {
        LoginScreen(onLoginSuccess = { loggedIn = true })
    } else {
        DashboardScreen(dao = dao)
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun LoginScreen(onLoginSuccess: () -> Unit) {
    var username by remember { mutableStateOf(TextFieldValue("")) }
    var password by remember { mutableStateOf(TextFieldValue("")) }
    var error by remember { mutableStateOf("") }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Phone Book Login") }) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = username,
                onValueChange = { username = it },
                label = { Text("Username") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password") },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    if (username.text == "root" && password.text == "root") {
                        error = ""
                        onLoginSuccess()
                    } else {
                        error = "Invalid username or password"
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Login")
            }

            if (error.isNotBlank()) {
                Text(error, color = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun DashboardScreen(dao: ContactDao) {
    val scope = rememberCoroutineScope()

    var selectedId by remember { mutableLongStateOf(0L) }
    var firstName by remember { mutableStateOf(TextFieldValue("")) }
    var lastName by remember { mutableStateOf(TextFieldValue("")) }
    var location by remember { mutableStateOf(TextFieldValue("")) }
    var phone by remember { mutableStateOf(TextFieldValue("")) }
    var search by remember { mutableStateOf(TextFieldValue("")) }

    val contacts by dao.searchContacts(search.text).collectAsState(initial = emptyList())

    fun clearForm() {
        selectedId = 0L
        firstName = TextFieldValue("")
        lastName = TextFieldValue("")
        location = TextFieldValue("")
        phone = TextFieldValue("")
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Phone Book Dashboard") }) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                label = { Text("Search") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = firstName,
                onValueChange = { firstName = it },
                label = { Text("First Name") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = lastName,
                onValueChange = { lastName = it },
                label = { Text("Last Name") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = location,
                onValueChange = { location = it },
                label = { Text("Location") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                label = { Text("Phone") },
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        if (firstName.text.isBlank() || phone.text.isBlank()) return@Button
                        scope.launch {
                            dao.insert(
                                ContactEntity(
                                    firstName = firstName.text.trim(),
                                    lastName = lastName.text.trim(),
                                    location = location.text.trim(),
                                    phone = phone.text.trim()
                                )
                            )
                            clearForm()
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Add")
                }

                Button(
                    onClick = {
                        if (selectedId == 0L) return@Button
                        scope.launch {
                            dao.update(
                                ContactEntity(
                                    id = selectedId,
                                    firstName = firstName.text.trim(),
                                    lastName = lastName.text.trim(),
                                    location = location.text.trim(),
                                    phone = phone.text.trim()
                                )
                            )
                            clearForm()
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Update")
                }

                Button(
                    onClick = {
                        if (selectedId == 0L) return@Button
                        scope.launch {
                            dao.deleteById(selectedId)
                            clearForm()
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Delete")
                }
            }

            Button(
                onClick = { clearForm() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Clear")
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(contacts) { contact ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                selectedId = contact.id
                                firstName = TextFieldValue(contact.firstName)
                                lastName = TextFieldValue(contact.lastName)
                                location = TextFieldValue(contact.location)
                                phone = TextFieldValue(contact.phone)
                            }
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("${contact.firstName} ${contact.lastName}")
                            Text(contact.location)
                            Text(contact.phone)
                            if (selectedId == contact.id) {
                                Text("Selected", color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Entity(tableName = "contacts")
data class ContactEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val firstName: String,
    val lastName: String,
    val location: String,
    val phone: String
)

@Dao
interface ContactDao {
    @Query(
        "SELECT * FROM contacts WHERE " +
            "firstName LIKE '%' || :query || '%' OR " +
            "lastName LIKE '%' || :query || '%' OR " +
            "location LIKE '%' || :query || '%' OR " +
            "phone LIKE '%' || :query || '%' " +
            "ORDER BY id DESC"
    )
    fun searchContacts(query: String): Flow<List<ContactEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(contact: ContactEntity)

    @Update
    suspend fun update(contact: ContactEntity)

    @Query("DELETE FROM contacts WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Database(entities = [ContactEntity::class], version = 1, exportSchema = false)
abstract class ContactDatabase : RoomDatabase() {
    abstract fun contactDao(): ContactDao
}
