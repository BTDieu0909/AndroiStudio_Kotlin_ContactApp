package com.osth.project_kotlin
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.motionEventSpy
import androidx.compose.ui.platform.LocalContext
import java.io.Serializable



@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopBar() {
    TopAppBar(
        title ={ Text("Danh Bạ Điện Thoại")},
        navigationIcon = {
            IconButton(onClick = { /* Xử lý nút quay lại */ }) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Quay lại"
                )
            }
        },
        actions = {
            IconButton(onClick = { /* Xử lý tìm kiếm */ }) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Tìm kiếm"
                )
            }
        },
        modifier = Modifier.background(Color.Red)
    )
}

data class Contact(val id: Int, val name: String, val phoneNumber: String)

val sampleContacts = mutableStateListOf(
    Contact(1, "Nguyen Van A", "0123456789"),
    Contact(2, "Le Thi B", "0987654321"),
    Contact(3, "Tran Van C", "0121987654")
)

@Composable
fun ContactListScreen(context: Context) {
    // val context= LocalContext.current
    var name by remember { mutableStateOf(TextFieldValue()) }
    var phoneNumber by remember { mutableStateOf(TextFieldValue()) }
    var selectedContact by remember { mutableStateOf<Contact?>(null) }
    var isEditing by remember { mutableStateOf(false) }


    // SEARCH
    var searchQuery by remember { mutableStateOf(TextFieldValue()) }
    val filteredContacts = remember(sampleContacts, searchQuery) {
        sampleContacts.filter {
            it.name.contains(searchQuery.text, ignoreCase = true) ||
                    it.phoneNumber.contains(searchQuery.text)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        //Thanh ứng dụng
        TopBar()
        // Text("Danh Bạ Điện Thoại", fontSize = 24.sp, modifier = Modifier.padding(bottom = 16.dp))



        // Ô tìm kiếm
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            label = { Text("Tìm kiếm theo tên / số") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search"
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp)
        )


        // Contact list section
        LazyColumn(modifier = Modifier.weight(1f)) {
            items(filteredContacts.size) { index ->
                val contact = filteredContacts[index]
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp)
                        .clickable { selectedContact = contact },
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(text = contact.name, fontSize = 18.sp)
                    Text(text = contact.phoneNumber, fontSize = 16.sp)
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        // Input fields
        TextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Tên liên hệ") },
            modifier = Modifier.fillMaxWidth().padding(8.dp)
        )
        TextField(
            value = phoneNumber,
            onValueChange = { phoneNumber = it },
            label = { Text("Số điện thoại") },
            modifier = Modifier.fillMaxWidth().padding(8.dp)
        )

        // Add contact button
        Button(
            onClick = {
                if (name.text.isNotBlank() && phoneNumber.text.isNotBlank()) {
                    val newContact = Contact(
                        id = (sampleContacts.maxOfOrNull { it.id } ?: 0) + 1,
                        name = name.text,
                        phoneNumber = phoneNumber.text
                    )
                    sampleContacts.add(newContact)
                    name = TextFieldValue("")
                    phoneNumber = TextFieldValue("")
                }
            },
            modifier = Modifier.padding(8.dp)
        ) {
            Text("Thêm liên hệ")
        }
    }
    // Contact Detail Dialog
    if (selectedContact != null) {
        AlertDialog(
            onDismissRequest = { selectedContact = null },
            confirmButton = {
                TextButton(onClick = { selectedContact = null }) {
                    Text("Đóng")
                }

                //thêm nút gọi vào hộp thoại để thực hiện chức năng gọi, nhưng chưa được
                // 1.GỌI
                TextButton(onClick = {
                    selectedContact?.let {
                        makeCall(context, it.phoneNumber)
                    }
                }) {
                    Text("Gọi")
                }

                // 2. Nút Sửa (MỚI)
                TextButton(onClick = { isEditing = true }) {
                    Text("Sửa")
                }

                // 3. Nút Xóa (MỚI)
                TextButton(onClick = {
                    sampleContacts.remove(selectedContact) // Xóa khỏi danh sách
                    selectedContact = null                 // Đóng hộp thoại
                }) {
                    Text("Xóa", color = Color.Red)
                }

                // SMS
                TextButton(onClick = {
                    selectedContact?.let {
                        sendSms(
                            context,
                            it.phoneNumber,
                            "Xin chào ${it.name}"
                        )
                    }
                }) {
                    Text("SMS")
                }

                // ĐIỀU HƯỚNG (Maps)
                TextButton(onClick = {
                    selectedContact?.let {
                        // Dùng tên liên hệ làm query trên Maps
                        openNavigation(context, it.name)
                    }
                }) {
                    Text("Điều hướng")
                }
            },



            title = { Text("Chi tiết Liên Hệ") },
            text = {
                Column {
                    Text("Tên: ${selectedContact?.name}")
                    Text("Số điện thoại: ${selectedContact?.phoneNumber}")
                }
            }
        )
    }
    // --- // Hộp thoại sửa liên hệ ---
    if (isEditing && selectedContact != null) {
        // Tạo biến tạm để hứng dữ liệu người dùng đang gõ sửa
        var editName by remember(selectedContact) {
            mutableStateOf(TextFieldValue(selectedContact!!.name))
        }
        var editPhone by remember(selectedContact) {
            mutableStateOf(TextFieldValue(selectedContact!!.phoneNumber))
        }


        AlertDialog(
            onDismissRequest = { isEditing = false }, // Bấm ra ngoài thì hủy sửa
            title = { Text("Cập nhật thông tin") },
            text = {
                Column {
                    // Ô nhập tên mới
                    TextField(
                        value = editName,
                        onValueChange = { editName = it },
                        label = { Text("Tên mới") }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    // Ô nhập số mới
                    TextField(
                        value = editPhone,
                        onValueChange = { editPhone = it },
                        label = { Text("Số điện thoại mới") }
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    // --- LOGIC LƯU DỮ LIỆU ---
                    // 1. Tìm vị trí (index) của người này trong danh sách gốc
                    val index = sampleContacts.indexOfFirst { it.id == selectedContact!!.id }

                    if (index != -1) {
                        // 2. Tạo bản sao mới với thông tin mới và đè vào vị trí cũ
                        sampleContacts[index] = sampleContacts[index].copy(
                            name = editName.text,
                            phoneNumber = editPhone.text
                        )
                        // 3. Cập nhật lại biến selectedContact để hiển thị đúng tên mới
                        selectedContact = sampleContacts[index]
                    }
                    // 4. Tắt chế độ sửa
                    isEditing = false
                }) {
                    Text("Lưu")
                }
            },
            dismissButton = {
                TextButton(onClick = { isEditing = false }) {
                    Text("Hủy")
                }
            }
        )
    }
}

// GỌI ĐIỆN – dùng ACTION_DIAL (khỏi xin quyền, mở sẵn app gọi)
fun makeCall(context: Context, phoneNumber: String) {
    val intent = Intent(Intent.ACTION_DIAL).apply {
        data = Uri.parse("tel:$phoneNumber")
    }
    context.startActivity(intent)
}

// GỬI SMS
fun sendSms(context: Context, phoneNumber: String, body: String = "") {
    val intent = Intent(Intent.ACTION_SENDTO).apply {
        data = Uri.parse("smsto:$phoneNumber")
        putExtra("sms_body", body)
    }
    context.startActivity(intent)
}

// ĐIỀU HƯỚNG GOOGLE MAPS
fun openNavigation(context: Context, query: String) {
    val gmmIntentUri = Uri.parse("google.navigation:q=${Uri.encode(query)}")
    val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri).apply {
        setPackage("com.google.android.apps.maps")
    }
    if (mapIntent.resolveActivity(context.packageManager) != null) {
        context.startActivity(mapIntent)
    } else {
        // fallback: mở map với geo search
        val fallbackUri = Uri.parse("geo:0,0?q=${Uri.encode(query)}")
        val fallbackIntent = Intent(Intent.ACTION_VIEW, fallbackUri)
        context.startActivity(fallbackIntent)
    }
}
 //Var: - Có thay đổi
//      - Được phép gán lại giá trị nhiều lần sau khi khai báo
//      - Tương đương với final
//-----------------------------////
//Val:  - Không thay đổi
//      - Không được phép gán lại sau lần khai báo đầu tiên