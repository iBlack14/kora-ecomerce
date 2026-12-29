package com.example.data.local

import com.example.R
import com.example.model.Brand
import com.example.model.Category
import com.example.model.Coupon
import com.example.model.Product
import com.example.model.ProductReview
import com.example.model.ProductVariant
import com.example.model.ProductVisualType
import com.example.model.PromoBanner

object CatalogSeed {

    val categories = listOf(
        Category(
            id = "audio_over_ear",
            name = "Audífonos",
            subcategories = listOf("Studio ANC", "Hi-Fi Cableado", "Gaming Pro"),
            imageRes = R.drawable.img_hero_studio
        ),
        Category(
            id = "earbuds",
            name = "In-Ear TWS",
            subcategories = listOf("Cancelación Activa", "Deportivos", "Compactos"),
            imageRes = R.drawable.img_prod_earbuds
        ),
        Category(
            id = "wearables",
            name = "Smartwatches",
            subcategories = listOf("Titanio Pro", "Fitness", "Correas"),
            imageRes = R.drawable.img_prod_smartwatch
        ),
        Category(
            id = "speakers",
            name = "Parlantes",
            subcategories = listOf("Escritorio", "Portátiles", "Multiroom"),
            imageRes = R.drawable.img_prod_speaker
        ),
        Category(
            id = "charging",
            name = "Carga Mag",
            subcategories = listOf("Bases Qi2", "Cargadores GaN", "Power Banks"),
            imageRes = R.drawable.img_prod_charger
        ),
        Category(
            id = "workspace",
            name = "Setup & Hubs",
            subcategories = listOf("Hubs USB-C", "Teclados", "Fundas"),
            imageRes = R.drawable.img_prod_hub
        )
    )

    val brands = listOf(
        Brand("kora_audio", "Kora Audio", "Ingeniería acústica de precisión", "Lima / Tokio"),
        Brand("aether", "Aether", "Wearables y sensores de titanio", "Zúrich"),
        Brand("voltlab", "VoltLab", "Energía GaN y carga magnética Qi2", "Seúl"),
        Brand("nordic_key", "Nordic Key", "Periféricos minimalistas de aluminio", "Copenhague"),
        Brand("monodesk", "MonoDesk", "Accesorios arquitectónicos de escritorio", "Berlín")
    )

    val promoBanners = listOf(
        PromoBanner(
            id = "promo_studio",
            badge = "NUEVO LANZAMIENTO",
            title = "Kora Studio One ANC",
            subtitle = "Audio espacial sin pérdidas y aluminio cepillado. Hasta 18% dscto. hoy.",
            ctaLabel = "Descubrir",
            targetProductId = "p_studio_one",
            imageRes = R.drawable.img_hero_studio
        ),
        PromoBanner(
            id = "promo_yape",
            badge = "EXCLUSIVO YAPE & PLIN",
            title = "S/ 45.00 menos en tu compra",
            subtitle = "Usa el cupón YAPE15 en pedidos desde S/ 350.00 con envío express gratis.",
            ctaLabel = "Ver ofertas",
            targetCategoryId = "earbuds",
            imageRes = R.drawable.img_prod_earbuds
        ),
        PromoBanner(
            id = "promo_setup",
            badge = "DESK ARCHITECTURE",
            title = "Renueva tu espacio mínimo",
            subtitle = "Combina carga magnética Qi2 y hubs Thunderbolt 4 con entrega hoy.",
            ctaLabel = "Explorar setup",
            targetCategoryId = "workspace",
            imageRes = R.drawable.img_prod_desk_setup
        )
    )

    val coupons = listOf(
        Coupon(
            code = "KORA10",
            title = "10% de descuento total",
            description = "Válido en todo el catálogo sin monto mínimo.",
            discountPercent = 10
        ),
        Coupon(
            code = "YAPE15",
            title = "S/ 45.00 de descuento directo",
            description = "Aplica en pedidos desde S/ 350.00 pagando con Yape, Plin o tarjeta.",
            flatDiscount = 45.0,
            minSubtotal = 350.0
        ),
        Coupon(
            code = "ENVIOGRATIS",
            title = "Envío Express sin costo",
            description = "Cubre el costo de envío Express en Lima Metropolitana.",
            freeShipping = true
        )
    )

    val products = listOf(
        Product(
            id = "p_studio_one",
            name = "Kora Studio One ANC",
            subtitle = "Audífonos inalámbricos de diadema con aluminio anodizado",
            brand = "Kora Audio",
            categoryId = "audio_over_ear",
            subcategory = "Studio ANC",
            price = 1299.0,
            originalPrice = 1549.0,
            rating = 4.9f,
            reviewCount = 342,
            description = "Diseñados acústicamente con transductores dinámicos de 40 mm y cancelación activa híbrida adaptativa de hasta 48 dB. Su diadema de acero inoxidable y copas de aluminio mecanizado equilibran aislamiento absoluto con confort durante jornadas completas.",
            highlights = listOf(
                "Cancelación activa híbrida adaptativa (48 dB)",
                "Audio Hi-Res lossless vía USB-C y Bluetooth 5.4",
                "Hasta 45 horas de batería + carga rápida (10 min = 5 h)",
                "Almohadillas magnéticas de espuma viscoelástica"
            ),
            specs = mapOf(
                "Transductores" to "40 mm neodimio personalizado",
                "Conectividad" to "Bluetooth 5.4 Multipunto, USB-C Audio, Jack 3.5 mm",
                "Autonomía" to "45 h con ANC / 60 h estándar",
                "Peso" to "268 gramos",
                "Códecs" to "LDAC, AAC, SBC, Lossless USB"
            ),
            warrantyInfo = "Garantía oficial Kora Perú de 24 meses con reemplazo directo.",
            deliveryEstimate = "Llega hoy en 2-4 horas en Lima",
            supportsStorePickup = true,
            visualType = ProductVisualType.HEADPHONES,
            primaryImageRes = R.drawable.img_hero_studio,
            variants = listOf(
                ProductVariant("v_so_graphite", "Grafito Mate", 0xFF1F242E, "Estándar", 0.0, 14),
                ProductVariant("v_so_silver", "Plata Cepillado", 0xFFD9DDE4, "Estándar", 0.0, 9),
                ProductVariant("v_so_sapphire", "Azul Zafiro", 0xFF0F52BA, "Edición Studio", 80.0, 5)
            ),
            reviews = listOf(
                ProductReview("r1", "Valeria Mendoza", 5.0f, "Hace 2 días", "El nivel de construcción en aluminio se siente superior. La cancelación en oficina es total."),
                ProductReview("r2", "Diego Salazar", 4.8f, "Hace 1 semana", "Sonido muy limpio y equilibrado, nada exagerado en bajos. El envío express llegó en 2 horas.")
            ),
            tags = setOf("recommended", "flash_deal", "bestseller", "popular"),
            relatedProductIds = listOf("p_airpods_pulse", "p_desk_speaker", "p_sleeve_pro")
        ),
        Product(
            id = "p_airpods_pulse",
            name = "Kora Pulse Buds Pro",
            subtitle = "Auriculares TWS con estuche de cerámica mate y audio espacial",
            brand = "Kora Audio",
            categoryId = "earbuds",
            subcategory = "Cancelación Activa",
            price = 649.0,
            originalPrice = 799.0,
            rating = 4.8f,
            reviewCount = 518,
            description = "Compactos, ligeros y con seis micrófonos beamforming para llamadas cristalinas incluso en calles con viento. Su estuche de acabado táctil mate admite carga inalámbrica magnética Qi2.",
            highlights = listOf(
                "Cancelación inteligente con modo Transparencia Natural",
                "Resistencia IPX5 al sudor y lluvia ligera",
                "32 horas totales con estuche de carga Qi2",
                "Cambio automático entre laptop y smartphone"
            ),
            specs = mapOf(
                "Drivers" to "11 mm diafragma de berilio",
                "Resistencia" to "IPX5 auriculares",
                "Autonomía" to "8 h continuas + 24 h en estuche",
                "Carga" to "USB-C y Carga Inalámbrica Qi2",
                "Latencia" to "Modo estudio 45 ms"
            ),
            warrantyInfo = "Garantía de 18 meses + cambio gratuito de almohadillas.",
            deliveryEstimate = "Llega hoy en 2 horas o recojo en tienda",
            supportsStorePickup = true,
            visualType = ProductVisualType.EARBUDS,
            primaryImageRes = R.drawable.img_prod_earbuds,
            variants = listOf(
                ProductVariant("v_pb_pearl", "Blanco Perla", 0xFFF2F3F5, "Estuche Qi2", 0.0, 22),
                ProductVariant("v_pb_titanium", "Titanio Natural", 0xFFA2A6AE, "Estuche Qi2", 0.0, 11),
                ProductVariant("v_pb_obsidian", "Obsidiana", 0xFF1A1D24, "Estuche Qi2", 20.0, 7)
            ),
            reviews = listOf(
                ProductReview("r3", "Camila Ríos", 5.0f, "Ayer", "Súper cómodos para correr y trabajar todo el día. Se emparejan al instante."),
                ProductReview("r4", "Andrés Vera", 4.7f, "Hace 5 días", "Excelente relación calidad-precio con el descuento de hoy.")
            ),
            tags = setOf("recommended", "flash_deal", "bestseller", "new", "popular"),
            relatedProductIds = listOf("p_mag_stand", "p_studio_one", "p_chrono_ti")
        ),
        Product(
            id = "p_chrono_ti",
            name = "Aether Chrono Titanium",
            subtitle = "Smartwatch de titanio grado 5 con cristal de zafiro AMOLED",
            brand = "Aether",
            categoryId = "wearables",
            subcategory = "Titanio Pro",
            price = 1490.0,
            originalPrice = 1690.0,
            rating = 4.9f,
            reviewCount = 214,
            description = "Caja de titanio aeroespacial cepillado con pantalla AMOLED LTPO de 2000 nits protegida por cristal de zafiro. Monitoreo cardíaco de precisión clínica, GPS de doble frecuencia y hasta 10 días de autonomía.",
            highlights = listOf(
                "Cristal de zafiro antirreflejo y caja de titanio",
                "GPS dual L1+L5 de alta precisión urbana",
                "Batería de hasta 10 días con uso típico",
                "Sumergible 5 ATM + métricas de recuperación"
            ),
            specs = mapOf(
                "Pantalla" to "1.47\" AMOLED LTPO 2000 nits",
                "Material" to "Titanio Grado 5 + Cristal Zafiro",
                "Sensores" to "ECG óptico, SpO2, Temperatura, Altímetro",
                "Batería" to "Hasta 10 días (carga magnética rápida)",
                "Compatibilidad" to "Android 9+ e iOS 15+"
            ),
            warrantyInfo = "Garantía extendida de 24 meses contra defectos de fábrica.",
            deliveryEstimate = "Envío estándar gratis o express hoy",
            supportsStorePickup = true,
            visualType = ProductVisualType.SMARTWATCH,
            primaryImageRes = R.drawable.img_prod_smartwatch,
            variants = listOf(
                ProductVariant("v_ct_45_graph", "Titanio Grafito", 0xFF393E48, "45 mm", 0.0, 8),
                ProductVariant("v_ct_41_silver", "Titanio Natural", 0xFFC5C9D0, "41 mm", -90.0, 12),
                ProductVariant("v_ct_45_blue", "Zafiro Oscuro", 0xFF173B75, "45 mm Trail", 50.0, 4)
            ),
            reviews = listOf(
                ProductReview("r5", "Rodrigo Paredes", 5.0f, "Hace 3 días", "Minimalismo puro en la muñeca. La batería de más de una semana cambia todo.")
            ),
            tags = setOf("recommended", "new", "popular"),
            relatedProductIds = listOf("p_airpods_pulse", "p_mag_stand", "p_strap_pack")
        ),
        Product(
            id = "p_desk_speaker",
            name = "Kora Monolith Mini",
            subtitle = "Parlante inalámbrico 360° en aluminio mecanizado",
            brand = "Kora Audio",
            categoryId = "speakers",
            subcategory = "Escritorio",
            price = 529.0,
            originalPrice = 619.0,
            rating = 4.8f,
            reviewCount = 179,
            description = "Un cilindro compacto de aluminio anodizado que proyecta sonido omnidireccional calibrado por DSP. Ideal para escritorios minimalistas y salas pequeñas, con posibilidad de emparejar dos unidades en estéreo real.",
            highlights = listOf(
                "Cuerpo unibody de aluminio acústico sin vibraciones",
                "Emparejamiento estéreo True Wireless en 1 toque",
                "Controles táctiles capacitivos superiores",
                "Autonomía portátil de 18 horas"
            ),
            specs = mapOf(
                "Potencia" to "30 W RMS Clase D",
                "Respuesta" to "55 Hz – 20 kHz",
                "Conectividad" to "Bluetooth 5.3, AirPlay-ready Wi-Fi, USB-C",
                "Dimensiones" to "112 x 98 mm",
                "Peso" to "640 gramos"
            ),
            warrantyInfo = "Garantía oficial Kora de 18 meses.",
            deliveryEstimate = "Llega hoy en 2-4 horas",
            supportsStorePickup = true,
            visualType = ProductVisualType.SPEAKER,
            primaryImageRes = R.drawable.img_prod_speaker,
            variants = listOf(
                ProductVariant("v_mm_space", "Gris Espacial", 0xFF6B707B, "Individual", 0.0, 16),
                ProductVariant("v_mm_silver", "Aluminio Plata", 0xFFDADDE2, "Individual", 0.0, 10)
            ),
            reviews = listOf(
                ProductReview("r6", "Sofía León", 4.9f, "Hace 4 días", "Suena mucho más grande de lo que parece y luce increíble junto al monitor.")
            ),
            tags = setOf("recommended", "bestseller", "flash_deal"),
            relatedProductIds = listOf("p_studio_one", "p_usbc_hub", "p_mag_stand")
        ),
        Product(
            id = "p_mag_stand",
            name = "VoltLab MagDock Qi2",
            subtitle = "Base de carga magnética rápida 15W en aluminio sólido",
            brand = "VoltLab",
            categoryId = "charging",
            subcategory = "Bases Qi2",
            price = 289.0,
            originalPrice = 349.0,
            rating = 4.7f,
            reviewCount = 265,
            description = "Soporte magnético articulado certificado Qi2 de 15W reales para smartphone y módulo oculto en la base para auriculares TWS. Base pesada antideslizante para retirar tu teléfono con una sola mano.",
            highlights = listOf(
                "Certificación oficial Qi2 de 15W de carga magnética",
                "Bisagra de acero ajustable hasta 65 grados",
                "Incluye cable trenzado USB-C de 1.5 m",
                "Protección térmica activa contra sobrecalentamiento"
            ),
            specs = mapOf(
                "Potencia" to "15 W Qi2 + 5 W base secundaria",
                "Material" to "Aleación de aluminio y silicona líquida",
                "Conector" to "USB-C PD (requiere 30W+)",
                "Peso" to "410 gramos"
            ),
            warrantyInfo = "Garantía VoltLab de 24 meses.",
            deliveryEstimate = "Llega hoy en 2 horas",
            supportsStorePickup = true,
            visualType = ProductVisualType.CHARGER,
            primaryImageRes = R.drawable.img_prod_charger,
            variants = listOf(
                ProductVariant("v_md_titanium", "Titanio Gris", 0xFF777C86, "Solo Base", 0.0, 25),
                ProductVariant("v_md_titanium_gan", "Titanio + Adaptador 35W", 0xFF777C86, "Kit Completo", 70.0, 12),
                ProductVariant("v_md_black", "Negro Mate", 0xFF1E222A, "Solo Base", 0.0, 15)
            ),
            reviews = listOf(
                ProductReview("r7", "Lucía Castro", 4.8f, "Hace 6 días", "La base es pesada y firme, el imán engancha perfecto.")
            ),
            tags = setOf("bestseller", "popular", "flash_deal"),
            relatedProductIds = listOf("p_usbc_hub", "p_airpods_pulse", "p_gan_65")
        ),
        Product(
            id = "p_usbc_hub",
            name = "MonoDesk Hub 8-en-1 Pro",
            subtitle = "Hub USB-C 10Gbps con HDMI 4K 60Hz, SD UHS-II y PD 100W",
            brand = "MonoDesk",
            categoryId = "workspace",
            subcategory = "Hubs USB-C",
            price = 259.0,
            originalPrice = null,
            rating = 4.9f,
            reviewCount = 143,
            description = "Expande tu laptop o tablet al instante con una carcasa CNC de aluminio disipadora de calor y cable coaxial trenzado ultra flexible.",
            highlights = listOf(
                "Salida HDMI 4K real a 60 Hz sin parpadeos",
                "Carga Pass-Through USB-C PD hasta 100W",
                "Lectores SD y microSD UHS-II simultáneos",
                "Ethernet Gigabit integrado"
            ),
            specs = mapOf(
                "Puertos" to "HDMI 4K60, 2x USB-A 10Gbps, USB-C Data, PD 100W, SD/TF, RJ45",
                "Material" to "Aluminio CNC anodizado",
                "Cable" to "20 cm trenzado de alta densidad"
            ),
            warrantyInfo = "Garantía de 18 meses.",
            deliveryEstimate = "Llega mañana gratis",
            supportsStorePickup = true,
            visualType = ProductVisualType.USB_HUB,
            primaryImageRes = R.drawable.img_prod_hub,
            variants = listOf(
                ProductVariant("v_hub_space", "Gris Espacial", 0xFF7B808A, "8 puertos", 0.0, 18),
                ProductVariant("v_hub_silver", "Plata", 0xFFD9DDE3, "8 puertos", 0.0, 9)
            ),
            reviews = listOf(
                ProductReview("r8", "Carlos Medina", 5.0f, "Hace 1 semana", "Cero calentamiento incluso con monitor 4K y disco SSD externo.")
            ),
            tags = setOf("recommended", "new", "bestseller"),
            relatedProductIds = listOf("p_mag_stand", "p_keyboard_low", "p_desk_speaker")
        ),
        Product(
            id = "p_keyboard_low",
            name = "Nordic Key Air 75",
            subtitle = "Teclado mecánico low-profile inalámbrico en aluminio",
            brand = "Nordic Key",
            categoryId = "workspace",
            subcategory = "Teclados",
            price = 589.0,
            originalPrice = 679.0,
            rating = 4.8f,
            reviewCount = 96,
            description = "Switches mecánicos silenciosos de perfil bajo sobre chasis de aluminio CNC y teclas PBT de doble inyección. Conecta hasta 3 dispositivos por Bluetooth o receptor 2.4 GHz de 1000 Hz.",
            highlights = listOf(
                "Layout compacto 75% con distribución Español ISO/ANSI",
                "Switches táctiles silenciosos intercambiables",
                "Retroiluminación blanca cálida regulable",
                "Compatible nativo macOS, Windows y Android"
            ),
            specs = mapOf(
                "Switches" to "Low-Profile Tactile Silent (45g)",
                "Conectividad" to "Bluetooth 5.1 (3 equipos), 2.4 GHz, USB-C",
                "Batería" to "3000 mAh (hasta 180 horas)",
                "Chasis" to "Aluminio mecanizado CNC"
            ),
            warrantyInfo = "Garantía de 24 meses + extractor de teclas incluido.",
            deliveryEstimate = "Llega hoy en 2-4 horas",
            supportsStorePickup = false,
            visualType = ProductVisualType.KEYBOARD,
            primaryImageRes = R.drawable.img_prod_desk_setup,
            variants = listOf(
                ProductVariant("v_kb_graphite", "Grafito", 0xFF2B303A, "Switch Silencioso", 0.0, 6),
                ProductVariant("v_kb_chalk", "Blanco Tiza", 0xFFECEEF2, "Switch Lineal", 0.0, 4)
            ),
            reviews = listOf(
                ProductReview("r9", "Andrea Soto", 4.9f, "Hace 5 días", "Escribir en este teclado es un placer y es súper silencioso para videollamadas.")
            ),
            tags = setOf("new", "popular", "recommended"),
            relatedProductIds = listOf("p_usbc_hub", "p_desk_speaker", "p_mag_stand")
        ),
        Product(
            id = "p_gan_65",
            name = "VoltLab GaN Nano 65W",
            subtitle = "Cargador ultracompacto 3 puertos USB-C / USB-A con enchufe plegable",
            brand = "VoltLab",
            categoryId = "charging",
            subcategory = "Cargadores GaN",
            price = 179.0,
            originalPrice = 219.0,
            rating = 4.8f,
            reviewCount = 412,
            description = "Tecnología Nitruro de Galio (GaN) de tercera generación capaz de cargar una laptop, un smartphone y tus audífonos simultáneamente ocupando la mitad de un cargador tradicional.",
            highlights = listOf(
                "65W reales USB-C Power Delivery PPS",
                "2 puertos USB-C + 1 puerto USB-A QC 4.0",
                "Enchufe plano compatible con tomacorrientes peruanos",
                "Control inteligente de temperatura 200 veces por segundo"
            ),
            specs = mapOf(
                "Salida Máxima" to "65 W combinados",
                "Puertos" to "2x USB-C PD 3.0 + 1x USB-A",
                "Dimensiones" to "52 x 50 x 30 mm",
                "Peso" to "115 gramos"
            ),
            warrantyInfo = "Garantía de 24 meses.",
            deliveryEstimate = "Llega hoy en 2 horas",
            supportsStorePickup = true,
            visualType = ProductVisualType.CHARGER,
            primaryImageRes = R.drawable.img_prod_charger,
            variants = listOf(
                ProductVariant("v_gan_white", "Blanco Studio", 0xFFF2F3F7, "65W", 0.0, 30),
                ProductVariant("v_gan_black", "Grafito", 0xFF1C2027, "65W", 0.0, 19)
            ),
            reviews = listOf(
                ProductReview("r10", "Fernando Quispe", 4.9f, "Hace 3 días", "Un solo cargador para mi MacBook y mi celular cuando viajo.")
            ),
            tags = setOf("bestseller", "popular"),
            relatedProductIds = listOf("p_mag_stand", "p_usbc_hub")
        ),
        Product(
            id = "p_sport_buds",
            name = "Kora Move Earbuds",
            subtitle = "Auriculares deportivos ultraligeros con ajuste ergonómico IPX7",
            brand = "Kora Audio",
            categoryId = "earbuds",
            subcategory = "Deportivos",
            price = 389.0,
            originalPrice = 459.0,
            rating = 4.6f,
            reviewCount = 132,
            description = "Diseñados para entrenamientos intensos bajo lluvia o sudor extremo. Aletas de silicona médica antideslizantes y modo ambiente seguro para correr en ciudad.",
            highlights = listOf(
                "Certificación IPX7 sumergible",
                "Bajos dinámicos con modo Ambiente Urbano",
                "10 horas continuas de batería en una carga"
            ),
            specs = mapOf(
                "Resistencia" to "IPX7",
                "Bluetooth" to "5.3 Dual Connection",
                "Peso por auricular" to "4.8 g"
            ),
            warrantyInfo = "Garantía oficial Kora de 12 meses.",
            deliveryEstimate = "Llega mañana gratis",
            supportsStorePickup = true,
            visualType = ProductVisualType.EARBUDS,
            primaryImageRes = R.drawable.img_prod_earbuds,
            variants = listOf(
                ProductVariant("v_kb_ice", "Gris Hielo", 0xFFE2E6EC, "Estándar", 0.0, 14),
                ProductVariant("v_kb_sapphire", "Azul Zafiro", 0xFF0F52BA, "Estándar", 0.0, 8)
            ),
            reviews = emptyList(),
            tags = setOf("flash_deal", "new"),
            relatedProductIds = listOf("p_airpods_pulse", "p_chrono_ti")
        ),
        Product(
            id = "p_studio_wired",
            name = "Kora Reference Monitor",
            subtitle = "Audífonos abiertos de estudio con cable trenzado balanceado",
            brand = "Kora Audio",
            categoryId = "audio_over_ear",
            subcategory = "Hi-Fi Cableado",
            price = 1890.0,
            originalPrice = null,
            rating = 5.0f,
            reviewCount = 48,
            description = "Edición de referencia para mezcla, masterización y audiófilos exigentes. Drivers planares magnéticos de baja distorsión armónica.",
            highlights = listOf(
                "Drivers planares magnéticos de 50 mm",
                "Cable balanceado OFC de 2 metros incluido",
                "Almohadillas de terciopelo acústico"
            ),
            specs = mapOf(
                "Impedancia" to "38 Ohms",
                "Sensibilidad" to "101 dB/mW",
                "Conector" to "3.5 mm + Adaptador 6.35 mm + Balanceado 4.4 mm"
            ),
            warrantyInfo = "Garantía Kora Reference de 36 meses.",
            deliveryEstimate = "Agotado temporalmente — Próximo ingreso en 5 días",
            supportsStorePickup = false,
            visualType = ProductVisualType.HEADPHONES,
            primaryImageRes = R.drawable.img_hero_studio,
            variants = listOf(
                ProductVariant("v_ref_silver", "Titanio Estudio", 0xFFB8BDC7, "Edición Limitada", 0.0, 0)
            ),
            reviews = listOf(
                ProductReview("r11", "Martín León", 5.0f, "Hace 2 semanas", "Transparencia increíble en medios y agudos.")
            ),
            tags = setOf("popular"),
            relatedProductIds = listOf("p_studio_one", "p_desk_speaker")
        ),
        Product(
            id = "p_sleeve_pro",
            name = "MonoDesk Sleeve 14\" Cuero Vegano",
            subtitle = "Funda magnética ultradelgada con interior de microfibra",
            brand = "MonoDesk",
            categoryId = "workspace",
            subcategory = "Fundas",
            price = 169.0,
            originalPrice = 199.0,
            rating = 4.7f,
            reviewCount = 87,
            description = "Protección minimalista sin cierres metálicos que rayen tu laptop. Cierre magnético invisible y bolsillo oculto para cables o documentos.",
            highlights = listOf(
                "Sin cremalleras metálicas expuestas",
                "Repelente a salpicaduras",
                "Compatible con laptops de 13\" y 14\""
            ),
            specs = mapOf(
                "Material" to "Poliuretano reciclado texturizado + Microfibra",
                "Compatibilidad" to "Laptops hasta 32.5 x 23 cm",
                "Grosor" to "6 mm"
            ),
            warrantyInfo = "Garantía de 12 meses.",
            deliveryEstimate = "Llega hoy en 2-4 horas",
            supportsStorePickup = true,
            visualType = ProductVisualType.SLEEVE,
            primaryImageRes = R.drawable.img_prod_hub,
            variants = listOf(
                ProductVariant("v_sl_graphite", "Grafito", 0xFF282C34, "14 pulgadas", 0.0, 19),
                ProductVariant("v_sl_sand", "Arena Suave", 0xFFD8D2C8, "14 pulgadas", 0.0, 11)
            ),
            reviews = emptyList(),
            tags = setOf("new"),
            relatedProductIds = listOf("p_usbc_hub", "p_keyboard_low")
        ),
        Product(
            id = "p_strap_pack",
            name = "Aether Correa Milanese Titanio",
            subtitle = "Malla metálica magnética ajustable para Chrono Titanium",
            brand = "Aether",
            categoryId = "wearables",
            subcategory = "Correas",
            price = 229.0,
            originalPrice = null,
            rating = 4.8f,
            reviewCount = 63,
            description = "Malla tejida en acero y titanio ligero con cierre magnético continuo que se adapta al milímetro a cualquier muñeca.",
            highlights = listOf(
                "Acople rápido sin herramientas de 22 mm",
                "Cierre magnético de alta retención",
                "Transpirable y resistente al agua"
            ),
            specs = mapOf(
                "Ancho" to "22 mm estándar",
                "Material" to "Malla de titanio PVD"
            ),
            warrantyInfo = "Garantía oficial Aether de 12 meses.",
            deliveryEstimate = "Llega mañana gratis",
            supportsStorePickup = true,
            visualType = ProductVisualType.SMARTWATCH,
            primaryImageRes = R.drawable.img_prod_smartwatch,
            variants = listOf(
                ProductVariant("v_st_black", "Grafito PVD", 0xFF22262E, "22 mm", 0.0, 15),
                ProductVariant("v_st_silver", "Titanio Natural", 0xFFC8CCD2, "22 mm", 0.0, 10)
            ),
            reviews = emptyList(),
            tags = setOf("recommended"),
            relatedProductIds = listOf("p_chrono_ti", "p_mag_stand")
        )
    )

    val popularSearches = listOf(
        "Audífonos ANC",
        "Kora Pulse Buds",
        "Cargador Qi2",
        "Smartwatch Titanio",
        "Hub USB-C",
        "Teclado mecánico",
        "Parlante aluminio"
    )

    val faqs = listOf(
        "¿Cómo funciona el pago con Yape o Plin?" to "Al elegir Yape o Plin en el checkout, verás el número/QR Kora y podrás ingresar tu código de aprobación de 6 dígitos para verificar el pago al instante.",
        "¿Cuánto demora el envío Express en Lima?" to "Los pedidos confirmados antes de las 5:00 PM llegan en una ventana de 2 a 4 horas en Lima Metropolitana. También puedes elegir recojo gratuito en Kora Studio Miraflores en 45 minutos.",
        "¿Cuál es la política de devoluciones y garantía?" to "Tienes 14 días calendario desde la entrega para solicitar cambio o devolución sin costo si el producto mantiene su empaque completo. Todos nuestros equipos cuentan con 12 a 36 meses de garantía oficial.",
        "¿Por qué un pedido puede aparecer con pago pendiente o rechazado?" to "Si elegiste transferencia bancaria o si tu entidad financiera rechazó la operación, la orden se registra como Pendiente o Rechazada y nunca se marca como pagada hasta validar la transacción."
    )

    const val TERMS_TEXT = """Términos y Condiciones de Uso — Kora Studio Perú

1. Objeto y Alcance
Kora ofrece productos tecnológicos, de audio y accesorios minimalistas con despacho en Lima Metropolitana y recojo en tienda autorizada.

2. Precios, Moneda y Cupones
Todos los precios se muestran en Soles peruanos (S/) e incluyen IGV (18%). Los cupones promocionales están sujetos a vigencia, monto mínimo y un uso por pedido.

3. Verificación de Pagos
Ningún pedido se considera pagado hasta completar la validación del medio de pago (tarjeta 3DS, código de operación Yape/Plin o abono confirmado en transferencia bancaria).

4. Cambios, Garantía y Devoluciones
Las devoluciones proceden dentro de los 14 días posteriores a la entrega. Los reembolsos a tarjeta, Yape o Plin se procesan dentro de 24 a 72 horas hábiles tras aprobar la revisión."""

    const val PRIVACY_TEXT = """Política de Privacidad y Protección de Datos — Kora

1. Responsable del Tratamiento
Kora protege tus datos personales conforme a la Ley N° 29733 de Protección de Datos Personales.

2. Datos que Recopilamos
Únicamente almacenamos la información necesaria para procesar tus pedidos, direcciones de entrega, historial de compras y preferencias de notificación.

3. Seguridad y Control
No compartimos tus datos con terceros ajenos al servicio de entrega. Puedes editar tu perfil, eliminar direcciones, desactivar alertas promocionales o cerrar sesión en cualquier momento desde tu Perfil."""
}
