package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.PaymentMethodType
import com.example.data.model.PaymentTransaction
import com.example.data.model.Product
import com.example.repository.CartItem
import com.example.repository.CommerceRepository
import com.example.repository.PlaceOrderResult
import com.example.ui.theme.*
import com.example.util.PdfInvoiceGenerator
import kotlinx.coroutines.launch

// Rich product catalog for STAR365 Supermarket & Marketplace
val sampleStar365Products = listOf(
    // Groceries & Food / المواد الغذائية
    Product(
        id = "star-01",
        title = "Medina Ajwa & Sukari Dates (1kg) / تمور عجوة وسكري",
        description = "Fresh premium Saudi dates from Medina Farms / تمور فاخرة طازجة من مزارع المدينة المنورة",
        price = 45.0,
        stock = 200,
        categoryId = "Groceries",
        vendorId = "star365-fresh"
    ),
    Product(
        id = "star-02",
        title = "Almarai Fresh Milk Full Cream (2L) / حليب المراعي طازج",
        description = "100% pure fresh cow milk / حليب بقر طازج 100% ممتاز",
        price = 11.50,
        stock = 300,
        categoryId = "Groceries",
        vendorId = "star365-fresh"
    ),
    Product(
        id = "star-03",
        title = "Saudi Arabic Kahwa Ground (500g) / قهوة عربية بالهيل",
        description = "Traditional green coffee blended with cardamom & saffron / قهوة فاخرة مع هيل وزعفران",
        price = 38.0,
        stock = 120,
        categoryId = "Groceries",
        vendorId = "star365-fresh"
    ),
    Product(
        id = "star-04",
        title = "Al Shalan White Basmati Rice (5kg) / أرز الشعلان بسمتي",
        description = "Super long grain Indian basmati rice / أرز بسمتي هندي عنبر ممتاز",
        price = 42.0,
        stock = 150,
        categoryId = "Groceries",
        vendorId = "star365-fresh"
    ),
    Product(
        id = "star-05",
        title = "Organic Wild Sidr Honey (500g) / عسل سدر بلدي فاخر",
        description = "100% natural raw Saudi Sidr honey / عسل سدر طبيعي 100%",
        price = 125.0,
        stock = 80,
        categoryId = "Groceries",
        vendorId = "star365-fresh"
    ),
    
    // Beverages & Snacks / المشروبات والمأكولات الخفيفة
    Product(
        id = "star-06",
        title = "Nova Bottled Mineral Water (24x330ml) / مياه نوفا صحية",
        description = "Low sodium bottled drinking water / مياه شرب صحية قليلة الصوديوم",
        price = 18.0,
        stock = 500,
        categoryId = "Beverages",
        vendorId = "star365-fresh"
    ),
    Product(
        id = "star-07",
        title = "Al Safi Natural Apple & Orange Juice (1L) / عصير طازج",
        description = "No added sugar 100% fruit juice / عصير طبيعي بدون إضافة سكر",
        price = 8.50,
        stock = 220,
        categoryId = "Beverages",
        vendorId = "star365-fresh"
    ),
    Product(
        id = "star-08",
        title = "Royal Mixed Roasted Nuts (500g) / مكسرات مشكلة فاخرة",
        description = "Pistachios, almonds, cashews & walnuts / فستق ولوز وكاجو وجوز محموص",
        price = 49.0,
        stock = 100,
        categoryId = "Beverages",
        vendorId = "star365-fresh"
    ),

    // Home & Cleaning / المستلزمات المنزلية والنظافة
    Product(
        id = "star-09",
        title = "Tide Automatic Detergent Powder (5kg) / مسحوق غسيل تايد",
        description = "High efficiency original scent washing powder / مسحوق الغسيل الأصلي للغسالات",
        price = 58.0,
        stock = 140,
        categoryId = "Home",
        vendorId = "star365-home"
    ),
    Product(
        id = "star-10",
        title = "Fairy Dishwashing Liquid Lemon (1.5L) / فيري ليمون",
        description = "Concentrated grease lifting dish soap / سائل غسيل الأطباق المطور بالليمون",
        price = 22.0,
        stock = 180,
        categoryId = "Home",
        vendorId = "star365-home"
    ),
    Product(
        id = "star-11",
        title = "Fine Soft Facial Tissues (10x200 Sheets) / فاين مناديل",
        description = "Sterilized 2-ply soft facial tissues / مناديل وجه ناعمة ومعقمة 10 عبوات",
        price = 29.0,
        stock = 250,
        categoryId = "Home",
        vendorId = "star365-home"
    ),

    // Electronics & Tech / الإلكترونيات والتقنية
    Product(
        id = "star-12",
        title = "Wireless Fast Charging Pad 15W / شاحن لاسلكي سريع",
        description = "Qi-certified desktop charger for iPhone & Android / شاحن لاسلكي ذكي سريعة 15 واط",
        price = 89.0,
        stock = 60,
        categoryId = "Electronics",
        vendorId = "star365-tech"
    ),
    Product(
        id = "star-13",
        title = "Smart Digital LED Desk Clock / ساعة مكتبية رقمية ذكية",
        description = "Alarm clock with indoor temperature & wireless pad / ساعة LED رقمية متعددة الوظائف",
        price = 115.0,
        stock = 45,
        categoryId = "Electronics",
        vendorId = "star365-tech"
    ),

    // Oud & Perfumes / العطور والعود
    Product(
        id = "star-14",
        title = "Royal Oud Wood Perfume Spray 100ml / عطر العود الملكي",
        description = "Authentic Arabian Oud fragrance spray / عطر عود شرقي فاخر وثابت",
        price = 149.0,
        stock = 50,
        categoryId = "Perfumes",
        vendorId = "star365-perfumes"
    ),
    Product(
        id = "star-15",
        title = "Luxurious Crystal Bukhoor Burner Set / طقم مبخرة كريستال",
        description = "Handcrafted crystal incense burner with tongs & tray / طقم مبخرة ملكي فاخر للمنزل",
        price = 85.0,
        stock = 40,
        categoryId = "Perfumes",
        vendorId = "star365-perfumes"
    ),
    Product(
        id = "thamp-01",
        title = "Thampmile Premium Saffron 1g / زعفران ثامبمايل الفاخر",
        description = "Pure Iranian saffron for cooking and gifting / زعفران نقي للطهي والهدايا",
        price = 95.0,
        stock = 50,
        categoryId = "Groceries",
        vendorId = "thampmile"
    ),
    Product(
        id = "thamp-02",
        title = "Thampmile Smart Home Voice Lamp / مصباح ذكي ثامبمايل",
        description = "Wi-Fi enabled LED lamp with voice control support / مصباح LED ذكي يدعم التحكم الصوتي",
        price = 165.0,
        stock = 35,
        categoryId = "Home",
        vendorId = "thampmile"
    ),
    Product(
        id = "thamp-03",
        title = "Thampmile Wireless Noise Cancelling Earbuds / سماعات ثامبمايل",
        description = "Compact wireless earbuds with active noise cancellation / سماعات لاسلكية مع إلغاء الضوضاء",
        price = 249.0,
        stock = 45,
        categoryId = "Electronics",
        vendorId = "thampmile"
    ),
    Product(
        id = "thamp-04",
        title = "Thampmile Oud Perfume Oil 15ml / عطر ثامبمايل العودي",
        description = "Long-lasting oud perfume oil with royal Arabian notes / عطر عودي فاخر بثبات عالي",
        price = 125.0,
        stock = 30,
        categoryId = "Perfumes",
        vendorId = "thampmile"
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StarMartShoppingScreen(
    repository: CommerceRepository = remember { CommerceRepository() },
    onBackToHub: () -> Unit,
    initialVendor: String = "All Vendors / الكل"
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All / الكل") }
    var selectedVendor by remember { mutableStateOf(initialVendor) }
    var cartItems by remember { mutableStateOf<List<CartItem>>(emptyList()) }
    var showCartModal by remember { mutableStateOf(false) }
    var selectedPaymentMethod by remember { mutableStateOf("Mada / مدى") }
    var promoCodeInput by remember { mutableStateOf("") }
    var discountApplied by remember { mutableStateOf(false) }
    var expressDeliverySelected by remember { mutableStateOf(true) }
    var isPlacingOrder by remember { mutableStateOf(false) }
    var orderSuccessDialog by remember { mutableStateOf<PlaceOrderResult.Success?>(null) }

    val categories = listOf("All / الكل", "Groceries", "Beverages", "Home", "Electronics", "Perfumes")
    val vendors = listOf("All Vendors / الكل", "STAR365", "Thampmile / ثامبمايل")

    val filteredProducts = remember(selectedCategory, selectedVendor, searchQuery) {
        sampleStar365Products.filter { product ->
            val matchesVendor = selectedVendor.startsWith("All") ||
                    (selectedVendor.startsWith("STAR365") && product.vendorId.startsWith("star365")) ||
                    (selectedVendor.startsWith("Thampmile") && product.vendorId.startsWith("thampmile"))
            val matchesCategory = selectedCategory.startsWith("All") || product.categoryId.equals(selectedCategory, ignoreCase = true)
            val matchesSearch = searchQuery.isBlank() ||
                    product.title.contains(searchQuery, ignoreCase = true) ||
                    product.description.contains(searchQuery, ignoreCase = true) ||
                    product.categoryId.contains(searchQuery, ignoreCase = true)
            matchesVendor && matchesCategory && matchesSearch
        }
    }

    val subtotal = cartItems.sumOf { it.product.price * it.quantity }
    val discountAmount = if (discountApplied) subtotal * 0.15 else 0.0
    val deliveryFee = if (expressDeliverySelected) 15.0 else 0.0
    val cartTotalBill = (subtotal - discountAmount + deliveryFee).coerceAtLeast(0.0)
    val cartItemCount = cartItems.sumOf { it.quantity }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Star, contentDescription = null, tint = GovGold, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("STAR365 + Thampmile Marketplace", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                        }
                        Text("Supermarket • Marketplace • Electronics • Home / متجر سوبرماركت365 و ثامبمايل", color = Color(0xFFA5F3FC), fontSize = 10.sp)
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBackToHub,
                        modifier = Modifier.testTag("star365_back_btn")
                    ) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                actions = {
                    BadgedBox(
                        badge = {
                            if (cartItemCount > 0) {
                                Badge(containerColor = GovGold) {
                                    Text("$cartItemCount", color = GovNavy, fontWeight = FontWeight.Bold)
                                }
                            }
                        },
                        modifier = Modifier.padding(end = 12.dp)
                    ) {
                        IconButton(
                            onClick = { showCartModal = true },
                            modifier = Modifier.testTag("star365_cart_btn")
                        ) {
                            Icon(Icons.Default.ShoppingCart, contentDescription = "Shopping Cart", tint = Color.White)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF15803D))
            )
        },
        containerColor = GovNavy
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(GovNavy)
        ) {
            // Banner & Delivery Bar
            Surface(
                color = Color(0xFF166534),
                contentColor = Color.White,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.FlashOn, contentDescription = null, tint = GovGold, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("30-Min Express Delivery in KSA / توصيل سريع خلال 30 دقيقة", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Text("ZATCA Tax Compliant", fontSize = 10.sp, color = GovEmeraldLight, fontWeight = FontWeight.Bold)
                }
            }

            // Search Bar Component
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search food, groceries, home products... / ابحث عن ما تريد", fontSize = 12.sp, color = GovTextMuted) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = GovGold) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear", tint = GovTextMuted)
                        }
                    }
                },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = GovGold,
                    unfocusedBorderColor = GovBorder,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedContainerColor = GovCardVariant,
                    unfocusedContainerColor = GovCardVariant
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .testTag("star365_search_input")
            )

            // Vendor Filter Scrollable Chips
            ScrollableTabRow(
                selectedTabIndex = vendors.indexOf(selectedVendor).coerceAtLeast(0),
                containerColor = GovNavy,
                contentColor = Color.White,
                edgePadding = 16.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                vendors.forEach { vendor ->
                    val isSelected = selectedVendor == vendor
                    Tab(
                        selected = isSelected,
                        onClick = { selectedVendor = vendor },
                        modifier = Modifier.padding(vertical = 4.dp, horizontal = 2.dp)
                    ) {
                        Surface(
                            color = if (isSelected) GovGold else GovCardVariant,
                            contentColor = if (isSelected) GovNavy else Color.White,
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(1.dp, if (isSelected) GovGold else GovBorder),
                            modifier = Modifier.padding(bottom = 6.dp)
                        ) {
                            Text(
                                text = vendor,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Category Filter Scrollable Chips
            ScrollableTabRow(
                selectedTabIndex = categories.indexOf(selectedCategory).coerceAtLeast(0),
                containerColor = GovNavy,
                contentColor = Color.White,
                edgePadding = 16.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                categories.forEach { cat ->
                    val isSelected = selectedCategory == cat
                    Tab(
                        selected = isSelected,
                        onClick = { selectedCategory = cat },
                        modifier = Modifier.padding(vertical = 4.dp, horizontal = 2.dp)
                    ) {
                        Surface(
                            color = if (isSelected) GovGold else GovCardVariant,
                            contentColor = if (isSelected) GovNavy else Color.White,
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(1.dp, if (isSelected) GovGold else GovBorder),
                            modifier = Modifier.padding(bottom = 6.dp)
                        ) {
                            Text(
                                text = cat,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Products Responsive Grid
            if (filteredProducts.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.SearchOff, contentDescription = null, tint = GovTextMuted, modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("No products found / لم يتم العثور على منتجات", color = GovTextMuted, fontSize = 14.sp)
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("star365_product_grid")
                ) {
                    items(filteredProducts, key = { it.id }) { product ->
                        val cartItem = cartItems.find { it.product.id == product.id }
                        val quantityInCart = cartItem?.quantity ?: 0

                        Star365ProductCard(
                            product = product,
                            quantityInCart = quantityInCart,
                            onAddToCart = {
                                val existingIdx = cartItems.indexOfFirst { it.product.id == product.id }
                                if (existingIdx >= 0) {
                                    val current = cartItems[existingIdx]
                                    if (current.quantity < product.stock) {
                                        cartItems = cartItems.toMutableList().apply {
                                            this[existingIdx] = current.copy(quantity = current.quantity + 1)
                                        }
                                    } else {
                                        Toast.makeText(context, "Stock limit reached / تم الوصول للحد الأقصى", Toast.LENGTH_SHORT).show()
                                    }
                                } else {
                                    cartItems = cartItems + CartItem(product, 1)
                                    Toast.makeText(context, "Added to STAR365 Cart / تم الإضافة", Toast.LENGTH_SHORT).show()
                                }
                            },
                            onRemoveFromCart = {
                                val existingIdx = cartItems.indexOfFirst { it.product.id == product.id }
                                if (existingIdx >= 0) {
                                    val current = cartItems[existingIdx]
                                    if (current.quantity > 1) {
                                        cartItems = cartItems.toMutableList().apply {
                                            this[existingIdx] = current.copy(quantity = current.quantity - 1)
                                        }
                                    } else {
                                        cartItems = cartItems.filter { it.product.id != product.id }
                                    }
                                }
                            }
                        )
                    }
                }
            }

            // Checkout Bottom Floating Bar
            if (cartItemCount > 0) {
                Surface(
                    color = GovCardSurface,
                    tonalElevation = 12.dp,
                    border = BorderStroke(1.dp, GovBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Total ($cartItemCount items) / الإجمالي:", color = GovTextMuted, fontSize = 11.sp)
                            Text("${String.format("%.2f", cartTotalBill)} SAR", color = GovGold, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = { showCartModal = true },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A)),
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier.testTag("star365_view_cart_btn")
                        ) {
                            Icon(Icons.Default.ShoppingBag, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Cart & Checkout / السلة", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                }
            }
        }
    }

    // STAR365 Cart & Checkout Sheet
    if (showCartModal) {
        AlertDialog(
            onDismissRequest = { if (!isPlacingOrder) showCartModal = false },
            containerColor = GovCardSurface,
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.ShoppingCart, contentDescription = null, tint = GovGold)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("STAR365 Cart / سلة التسوق", color = GovTextPrimary, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    }
                    IconButton(onClick = { showCartModal = false }) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = GovTextMuted)
                    }
                }
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    if (cartItems.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Your STAR365 cart is empty / السلة فارغة", color = GovTextMuted)
                        }
                    } else {
                        LazyColumn(modifier = Modifier.heightIn(max = 200.dp)) {
                            items(cartItems) { item ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(item.product.title, color = GovTextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                                        Text("${item.product.price} SAR x ${item.quantity}", color = GovGold, fontSize = 11.sp)
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(
                                            onClick = {
                                                if (item.quantity > 1) {
                                                    val idx = cartItems.indexOf(item)
                                                    cartItems = cartItems.toMutableList().apply {
                                                        this[idx] = item.copy(quantity = item.quantity - 1)
                                                    }
                                                } else {
                                                    cartItems = cartItems.filter { it.product.id != item.product.id }
                                                }
                                            },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(Icons.Default.RemoveCircleOutline, contentDescription = "Decrease", tint = Color.Red)
                                        }
                                        Text("${item.quantity}", color = GovTextPrimary, modifier = Modifier.padding(horizontal = 6.dp), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        IconButton(
                                            onClick = {
                                                if (item.quantity < item.product.stock) {
                                                    val idx = cartItems.indexOf(item)
                                                    cartItems = cartItems.toMutableList().apply {
                                                        this[idx] = item.copy(quantity = item.quantity + 1)
                                                    }
                                                }
                                            },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(Icons.Default.AddCircleOutline, contentDescription = "Increase", tint = GovEmeraldLight)
                                        }
                                    }
                                }
                                HorizontalDivider(color = GovBorder)
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Promo Code Input Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = promoCodeInput,
                                onValueChange = { promoCodeInput = it },
                                placeholder = { Text("Coupon (Use STAR15)", fontSize = 11.sp, color = GovTextMuted) },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = GovGold,
                                    unfocusedBorderColor = GovBorder,
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedContainerColor = GovCardVariant,
                                    unfocusedContainerColor = GovCardVariant
                                )
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Button(
                                onClick = {
                                    if (promoCodeInput.trim().equals("STAR15", ignoreCase = true)) {
                                        discountApplied = true
                                        Toast.makeText(context, "15% Promo Discount Applied! / تم تطبيق الخصم", Toast.LENGTH_SHORT).show()
                                    } else {
                                        Toast.makeText(context, "Invalid Code. Use 'STAR15'", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = GovGold),
                                modifier = Modifier.height(44.dp)
                            ) {
                                Text("Apply", color = GovNavy, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Price Calculation Breakdown
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(GovCardVariant, RoundedCornerShape(8.dp))
                                .padding(8.dp)
                        ) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Subtotal / المجموع الفرعي:", color = GovTextMuted, fontSize = 11.sp)
                                Text("${String.format("%.2f", subtotal)} SAR", color = Color.White, fontSize = 11.sp)
                            }
                            if (discountApplied) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Promo Discount (15%):", color = GovEmeraldLight, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    Text("-${String.format("%.2f", discountAmount)} SAR", color = GovEmeraldLight, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("30-Min Express Delivery Fee:", color = GovTextMuted, fontSize = 11.sp)
                                Text("${deliveryFee} SAR", color = Color.White, fontSize = 11.sp)
                            }
                            HorizontalDivider(color = GovBorder, modifier = Modifier.padding(vertical = 4.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Grand Total (incl. 15% VAT):", color = GovTextPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Text("${String.format("%.2f", cartTotalBill)} SAR", color = GovGold, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Text("Payment Rail / طريقة الدفع:", color = GovTextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))

                        val methods = listOf("Mada / مدى", "Apple Pay / أبل باي", "STC Pay / اس تي سي باي", "Tabby (4x) / تابي", "SADAD (Biller 050)")
                        Column {
                            methods.forEach { method ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 1.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = selectedPaymentMethod == method,
                                        onClick = { selectedPaymentMethod = method },
                                        colors = RadioButtonDefaults.colors(selectedColor = GovGold)
                                    )
                                    Text(method, color = GovTextPrimary, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                if (cartItems.isNotEmpty()) {
                    Button(
                        onClick = {
                            coroutineScope.launch {
                                isPlacingOrder = true
                                val result = repository.placeOrder(
                                    customerId = "star365-cust-saudi",
                                    cartItems = cartItems,
                                    paymentMethod = selectedPaymentMethod
                                )
                                isPlacingOrder = false
                                showCartModal = false
                                when (result) {
                                    is PlaceOrderResult.Success -> {
                                        orderSuccessDialog = result
                                        cartItems = emptyList()
                                    }
                                    is PlaceOrderResult.Error -> {
                                        Toast.makeText(context, result.errorMessage, Toast.LENGTH_LONG).show()
                                    }
                                }
                            }
                        },
                        enabled = !isPlacingOrder,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("star365_place_order_btn")
                    ) {
                        if (isPlacingOrder) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp))
                        } else {
                            Text("Confirm & Pay (${String.format("%.2f", cartTotalBill)} SAR) / الشراء", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        )
    }

    // Success & ZATCA Invoice Dialog
    orderSuccessDialog?.let { result ->
        AlertDialog(
            onDismissRequest = { orderSuccessDialog = null },
            containerColor = GovCardSurface,
            icon = {
                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF16A34A), modifier = Modifier.size(48.dp))
            },
            title = {
                Text("STAR365 Order Confirmed!", color = GovTextPrimary, fontWeight = FontWeight.Bold, fontSize = 17.sp)
            },
            text = {
                Column {
                    Text(result.message, color = GovEmeraldLight, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Order Ref / رقم الطلب: ${result.order.id.take(8).uppercase()}", color = GovTextMuted, fontSize = 11.sp)
                    Text("Amount Paid / المبلغ المدفوع: ${result.order.totalAmount} SAR", color = GovGold, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Text("Payment Method: ${result.order.paymentMethod}", color = GovTextPrimary, fontSize = 11.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("ZATCA Tax Invoice Reference:", color = GovTextMuted, fontSize = 11.sp)
                    Text(result.paymentUrl, color = Color(0xFF60A5FA), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = {
                            val pType = when {
                                result.order.paymentMethod.contains("Mada", ignoreCase = true) -> PaymentMethodType.MADA
                                result.order.paymentMethod.contains("Apple", ignoreCase = true) -> PaymentMethodType.APPLE_PAY
                                result.order.paymentMethod.contains("Tabby", ignoreCase = true) -> PaymentMethodType.TABBY
                                result.order.paymentMethod.contains("Tamara", ignoreCase = true) -> PaymentMethodType.TAMARA
                                result.order.paymentMethod.contains("SADAD", ignoreCase = true) -> PaymentMethodType.SADAD
                                else -> PaymentMethodType.MADA
                            }
                            val txn = PaymentTransaction(
                                transactionId = "STAR365-" + result.order.id.take(8).uppercase(),
                                requestId = "ORD-" + result.order.id.take(6).uppercase(),
                                serviceName = "STAR365 Supermarket Order",
                                amountSar = result.order.totalAmount,
                                paymentMethod = pType,
                                timestamp = result.order.createdAt,
                                sadadBillerCode = "050",
                                sadadBillNumber = "05099" + (10000..99999).random(),
                                status = "SUCCESS",
                                authCode = "AUTH-" + (100000..999999).random()
                            )
                            PdfInvoiceGenerator.generateAndShareInvoice(context, txn)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GovCardVariant),
                        border = BorderStroke(1.dp, GovGold),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = GovGold, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Download ZATCA PDF Receipt / تنزيل الفاتورة", color = GovGold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { orderSuccessDialog = null },
                    colors = ButtonDefaults.buttonColors(containerColor = GovGold)
                ) {
                    Text("Done / تم", color = GovNavy, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
fun Star365ProductCard(
    product: Product,
    quantityInCart: Int,
    onAddToCart: () -> Unit,
    onRemoveFromCart: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = GovCardSurface),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, if (quantityInCart > 0) GovGold else GovBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("product_card_${product.id}")
    ) {
        Column(
            modifier = Modifier.padding(10.dp)
        ) {
            // Category Icon Visual Box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(85.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(GovCardVariant),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = when (product.categoryId) {
                        "Groceries" -> Icons.Default.RiceBowl
                        "Beverages" -> Icons.Default.LocalCafe
                        "Home" -> Icons.Default.CleaningServices
                        "Electronics" -> Icons.Default.Devices
                        "Perfumes" -> Icons.Default.LocalMall
                        else -> Icons.Default.ShoppingBag
                    },
                    contentDescription = null,
                    tint = GovEmeraldLight,
                    modifier = Modifier.size(38.dp)
                )

                // KSA Quality Badge
                Surface(
                    color = Color(0xFF15803D),
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(4.dp)
                ) {
                    Text("STAR365", color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp))
                }

                if (quantityInCart > 0) {
                    Surface(
                        color = GovGold,
                        shape = CircleShape,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(4.dp)
                    ) {
                        Text("$quantityInCart", color = GovNavy, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = product.title,
                color = GovTextPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = product.description,
                color = GovTextMuted,
                fontSize = 10.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("${product.price} SAR", color = GovGold, fontSize = 13.sp, fontWeight = FontWeight.Bold)

                if (quantityInCart == 0) {
                    Button(
                        onClick = onAddToCart,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A)),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.height(30.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Add", tint = Color.White, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(2.dp))
                        Text("Add", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .background(GovCardVariant, RoundedCornerShape(12.dp))
                            .border(BorderStroke(1.dp, GovGold), RoundedCornerShape(12.dp))
                    ) {
                        IconButton(
                            onClick = onRemoveFromCart,
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(Icons.Default.Remove, contentDescription = "Decrease", tint = Color.Red, modifier = Modifier.size(14.dp))
                        }
                        Text("$quantityInCart", color = GovGold, fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 4.dp))
                        IconButton(
                            onClick = onAddToCart,
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Increase", tint = GovEmeraldLight, modifier = Modifier.size(14.dp))
                        }
                    }
                }
            }
        }
    }
}
