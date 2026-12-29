package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.KoraLogoMark
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private enum class WelcomeStep {
    SPLASH,
    ONBOARDING,
    SIGN_IN,
    REGISTER,
    RECOVER_PASSWORD,
    VERIFY_ACCOUNT
}

private data class OnboardingSlide(
    val tag: String,
    val title: String,
    val subtitle: String,
    val imageRes: Int
)

private val onboardingSlides = listOf(
    OnboardingSlide(
        tag = "DISEÑO Y ACÚSTICA",
        title = "Tecnología con pureza de estudio",
        subtitle = "Audífonos, wearables y accesorios seleccionados con estándares arquitectónicos de diseño.",
        imageRes = R.drawable.img_hero_studio
    ),
    OnboardingSlide(
        tag = "COMPRA EN SEGUNDOS",
        title = "Entrega express el mismo día",
        subtitle = "Paga con Yape, Plin, tarjeta o transferencia verificada y sigue a tu repartidor en tiempo real.",
        imageRes = R.drawable.img_prod_earbuds
    ),
    OnboardingSlide(
        tag = "MODO DEMOSTRACIÓN",
        title = "Experiencia completa comprador y vendedor",
        subtitle = "Explora el catálogo, simula pagos y avanza estados de envío en vivo desde cualquier pedido.",
        imageRes = R.drawable.img_prod_desk_setup
    )
)

@Composable
fun WelcomeAuthScreen(
    onContinueGuest: () -> Unit,
    onEnterSeller: () -> Unit,
    onSignIn: (email: String, name: String) -> Unit,
    onRegister: (name: String, email: String, phone: String) -> Unit,
    onVerifyAccount: () -> Unit
) {
    var step by remember { mutableStateOf(WelcomeStep.SPLASH) }
    var registeredEmail by remember { mutableStateOf("mateo.paredes@kora.pe") }

    LaunchedEffect(Unit) {
        delay(950)
        if (step == WelcomeStep.SPLASH) {
            step = WelcomeStep.ONBOARDING
        }
    }

    if (step != WelcomeStep.SPLASH && step != WelcomeStep.ONBOARDING) {
        BackHandler {
            step = when (step) {
                WelcomeStep.RECOVER_PASSWORD -> WelcomeStep.SIGN_IN
                WelcomeStep.VERIFY_ACCOUNT -> WelcomeStep.REGISTER
                else -> WelcomeStep.ONBOARDING
            }
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        AnimatedContent(
            targetState = step,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "welcomeStep"
        ) { currentStep ->
            when (currentStep) {
                WelcomeStep.SPLASH -> SplashContent()
                WelcomeStep.ONBOARDING -> OnboardingContent(
                    onSkipOrGuest = onContinueGuest,
                    onEnterSeller = onEnterSeller,
                    onGoSignIn = { step = WelcomeStep.SIGN_IN },
                    onGoRegister = { step = WelcomeStep.REGISTER }
                )
                WelcomeStep.SIGN_IN -> SignInContent(
                    onBack = { step = WelcomeStep.ONBOARDING },
                    onSignInSuccess = { email ->
                        val inferredName = email.substringBefore("@")
                            .replace(".", " ")
                            .split(" ")
                            .joinToString(" ") { part ->
                                part.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
                            }.ifBlank { "Mateo Paredes" }
                        onSignIn(email, inferredName)
                    },
                    onGoRegister = { step = WelcomeStep.REGISTER },
                    onGoRecover = { step = WelcomeStep.RECOVER_PASSWORD },
                    onContinueGuest = onContinueGuest,
                    onEnterSeller = onEnterSeller
                )
                WelcomeStep.REGISTER -> RegisterContent(
                    onBack = { step = WelcomeStep.ONBOARDING },
                    onRegisterSubmit = { name, email, phone ->
                        registeredEmail = email
                        onRegister(name, email, phone)
                        step = WelcomeStep.VERIFY_ACCOUNT
                    },
                    onGoSignIn = { step = WelcomeStep.SIGN_IN }
                )
                WelcomeStep.RECOVER_PASSWORD -> RecoverPasswordContent(
                    onBack = { step = WelcomeStep.SIGN_IN }
                )
                WelcomeStep.VERIFY_ACCOUNT -> VerifyAccountContent(
                    email = registeredEmail,
                    onBack = { step = WelcomeStep.REGISTER },
                    onVerified = {
                        onVerifyAccount()
                    }
                )
            }
        }
    }
}

@Composable
private fun SplashContent() {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    val scale by animateFloatAsState(
        targetValue = if (visible) 1f else 0.72f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "splashScale"
    )
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        label = "splashAlpha"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFFFFFBF5), Color(0xFFEFE7FF))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .scale(scale)
                .alpha(alpha)
        ) {
            Surface(
                color = Color.White,
                shadowElevation = 6.dp,
                shape = RoundedCornerShape(26.dp),
                modifier = Modifier.size(92.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    KoraLogoMark(
                        size = 58.dp,
                        primaryColor = Color(0xFF281D3B),
                        accentColor = Color(0xFF7950E8)
                    )
                }
            }
            Spacer(Modifier.height(18.dp))
            Text(
                text = "KORA",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF281D3B)
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Ingeniería y sonido minimalista",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF6B6080)
            )
        }
    }
}

@Composable
private fun OnboardingContent(
    onSkipOrGuest: () -> Unit,
    onEnterSeller: () -> Unit,
    onGoSignIn: () -> Unit,
    onGoRegister: () -> Unit
) {
    val pagerState = rememberPagerState(pageCount = { onboardingSlides.size })
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        KoraLogoMark(
                            size = 22.dp,
                            primaryColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            accentColor = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                Spacer(Modifier.width(10.dp))
                Text(
                    text = "Kora Studio",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            TextButton(
                onClick = onSkipOrGuest,
                modifier = Modifier.testTag("onboarding_skip_btn")
            ) {
                Text("Omitir")
            }
        }

        Spacer(Modifier.height(10.dp))

        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = 560.dp)
        ) { page ->
            val slide = onboardingSlides[page]
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clip(RoundedCornerShape(28.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Image(
                        painter = painterResource(id = slide.imageRes),
                        contentDescription = slide.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.38f))
                                )
                            )
                    )
                    Surface(
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                        shape = CircleShape,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(16.dp)
                    ) {
                        Text(
                            text = slide.tag,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }

                Spacer(Modifier.height(22.dp))
                Text(
                    text = slide.title,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = slide.subtitle,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        // Page Indicators
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(onboardingSlides.size) { idx ->
                val isSelected = pagerState.currentPage == idx
                Box(
                    modifier = Modifier
                        .height(6.dp)
                        .width(if (isSelected) 26.dp else 8.dp)
                        .clip(CircleShape)
                        .background(
                            if (isSelected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outline
                        )
                )
            }
        }

        Spacer(Modifier.height(20.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = {
                    if (pagerState.currentPage < onboardingSlides.lastIndex) {
                        scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                    } else {
                        onSkipOrGuest()
                    }
                },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("onboarding_start_btn")
            ) {
                Text(
                    text = if (pagerState.currentPage < onboardingSlides.lastIndex) "Siguiente" else "Empezar",
                    style = MaterialTheme.typography.titleMedium
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onGoSignIn,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("onboarding_login_btn")
                ) {
                    Text("Iniciar sesión")
                }
                OutlinedButton(
                    onClick = onGoRegister,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("onboarding_register_btn")
                ) {
                    Text("Registrarse")
                }
            }

            OutlinedButton(
                onClick = onEnterSeller,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                    contentColor = MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("onboarding_seller_btn")
            ) {
                Icon(Icons.Filled.Storefront, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Ingresar como Vendedor (Panel Tienda)", fontWeight = FontWeight.SemiBold)
            }

            TextButton(
                onClick = onSkipOrGuest,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .testTag("onboarding_guest_btn")
            ) {
                Text(
                    text = "Explorar la tienda como invitado",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun SignInContent(
    onBack: () -> Unit,
    onSignInSuccess: (String) -> Unit,
    onGoRegister: () -> Unit,
    onGoRecover: () -> Unit,
    onContinueGuest: () -> Unit,
    onEnterSeller: () -> Unit
) {
    var email by remember { mutableStateOf("mateo.paredes@kora.pe") }
    var password by remember { mutableStateOf("KoraDemo2026") }
    var showPassword by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    fun submit() {
        when {
            !email.contains("@") || !email.contains(".") -> errorMsg = "Ingresa un correo electrónico válido."
            password.length < 6 -> errorMsg = "La contraseña debe tener al menos 6 caracteres."
            else -> onSignInSuccess(email.trim())
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
            .widthIn(max = 520.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
        }

        Text(
            text = "Bienvenido de vuelta",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Accede con tu cuenta demo precargada o ingresa cualquier correo válido para probar.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        OutlinedTextField(
            value = email,
            onValueChange = { email = it; errorMsg = null },
            label = { Text("Correo electrónico") },
            leadingIcon = { Icon(Icons.Filled.Email, contentDescription = null) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = password,
            onValueChange = { password = it; errorMsg = null },
            label = { Text("Contraseña") },
            leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) },
            trailingIcon = {
                IconButton(onClick = { showPassword = !showPassword }) {
                    Icon(
                        imageVector = if (showPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                        contentDescription = "Mostrar contraseña"
                    )
                }
            },
            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { submit() }),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )

        if (errorMsg != null) {
            Text(
                text = errorMsg!!,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }

        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
            TextButton(onClick = onGoRecover) {
                Text("¿Olvidaste tu contraseña?")
            }
        }

        Button(
            onClick = { submit() },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("login_submit_btn")
        ) {
            Text("Iniciar sesión", style = MaterialTheme.typography.titleMedium)
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("¿Aún no tienes cuenta?", style = MaterialTheme.typography.bodyMedium)
            TextButton(onClick = onGoRegister) {
                Text("Crear cuenta")
            }
        }

        OutlinedButton(
            onClick = onEnterSeller,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("login_seller_btn")
        ) {
            Icon(Icons.Filled.Storefront, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Ingresar como Vendedor")
        }

        TextButton(
            onClick = onContinueGuest,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text("Continuar como invitado", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun RegisterContent(
    onBack: () -> Unit,
    onRegisterSubmit: (name: String, email: String, phone: String) -> Unit,
    onGoSignIn: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("+51 9") }
    var password by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    fun submit() {
        when {
            name.trim().length < 2 -> errorMsg = "Ingresa tu nombre completo."
            !email.contains("@") || !email.contains(".") -> errorMsg = "Ingresa un correo electrónico válido."
            phone.trim().length < 9 -> errorMsg = "Ingresa un número de celular válido."
            password.length < 6 -> errorMsg = "La contraseña debe tener al menos 6 caracteres."
            else -> onRegisterSubmit(name.trim(), email.trim(), phone.trim())
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
            .widthIn(max = 520.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
        }

        Text(
            text = "Crea tu cuenta Kora",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Guarda tus favoritos, cupones y seguimiento de pedidos en la tienda.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        OutlinedTextField(
            value = name,
            onValueChange = { name = it; errorMsg = null },
            label = { Text("Nombre completo") },
            leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = email,
            onValueChange = { email = it; errorMsg = null },
            label = { Text("Correo electrónico") },
            leadingIcon = { Icon(Icons.Filled.Email, contentDescription = null) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = phone,
            onValueChange = { phone = it; errorMsg = null },
            label = { Text("Celular (para Yape/Plin y entregas)") },
            leadingIcon = { Icon(Icons.Filled.Phone, contentDescription = null) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Next),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = password,
            onValueChange = { password = it; errorMsg = null },
            label = { Text("Contraseña (mín. 6 caracteres)") },
            leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) },
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { submit() }),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )

        if (errorMsg != null) {
            Text(errorMsg!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }

        Spacer(Modifier.height(4.dp))
        Button(
            onClick = { submit() },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Text("Continuar y verificar")
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("¿Ya tienes cuenta?", style = MaterialTheme.typography.bodyMedium)
            TextButton(onClick = onGoSignIn) {
                Text("Inicia sesión")
            }
        }
    }
}

@Composable
private fun RecoverPasswordContent(onBack: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var sent by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
            .widthIn(max = 520.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
        }

        Text(
            text = "Recuperar contraseña",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        if (!sent) {
            Text(
                text = "Ingresa tu correo registrado y te enviaremos un enlace seguro para restablecer tu acceso.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            OutlinedTextField(
                value = email,
                onValueChange = { email = it; errorMsg = null },
                label = { Text("Correo electrónico") },
                leadingIcon = { Icon(Icons.Filled.Email, contentDescription = null) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Done),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            if (errorMsg != null) {
                Text(errorMsg!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
            Button(
                onClick = {
                    if (!email.contains("@")) errorMsg = "Ingresa un correo válido."
                    else sent = true
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text("Enviar instrucciones")
            }
        } else {
            Surface(
                color = MaterialTheme.colorScheme.tertiaryContainer,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(40.dp)
                    )
                    Text(
                        text = "Correo de recuperación enviado",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Revisa la bandeja de $email (demo local: puedes volver e iniciar sesión con tu contraseña).",
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center
                    )
                }
            }
            Button(
                onClick = onBack,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text("Volver a Iniciar sesión")
            }
        }
    }
}

@Composable
private fun VerifyAccountContent(
    email: String,
    onBack: () -> Unit,
    onVerified: () -> Unit
) {
    var code by remember { mutableStateOf("482910") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
            .widthIn(max = 520.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
        }

        Text(
            text = "Verificación de cuenta",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Ingresa el código de 6 dígitos enviado a $email. (Código demo prellenado: 482910)",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        OutlinedTextField(
            value = code,
            onValueChange = { if (it.length <= 6 && it.all { ch -> ch.isDigit() }) { code = it; errorMsg = null } },
            label = { Text("Código de verificación (6 dígitos)") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )

        if (errorMsg != null) {
            Text(errorMsg!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }

        Button(
            onClick = {
                if (code.length < 6) errorMsg = "Ingresa los 6 dígitos del código."
                else onVerified()
            },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Text("Verificar e ingresar")
        }
    }
}
