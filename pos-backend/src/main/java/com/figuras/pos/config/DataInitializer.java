package com.figuras.pos.config;

import com.figuras.pos.entity.Producto;
import com.figuras.pos.entity.Usuario;
import com.figuras.pos.entity.enums.RolNombre;
import com.figuras.pos.repository.ProductoRepository;
import com.figuras.pos.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final ProductoRepository productoRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        inicializarUsuarios();
        inicializarProductos();
    }

    private void inicializarUsuarios() {
        if (usuarioRepository.count() == 0) {
            log.info("Inicializando usuarios por defecto...");

            // Admin
            Usuario admin = Usuario.builder()
                    .run("111111111")
                    .nombre("Jose Pizarro")
                    .correo("jose@shinobi7.cl")
                    .password(passwordEncoder.encode("admin1234"))
                    .rol(RolNombre.ADMINISTRADOR)
                    .activo(true)
                    .build();
            usuarioRepository.save(admin);

            // Vendedor
            Usuario vendedor = Usuario.builder()
                    .run("184567890")
                    .nombre("Camila Soto")
                    .correo("camila@gmail.com")
                    .password(passwordEncoder.encode("password123"))
                    .rol(RolNombre.VENDEDOR)
                    .activo(true)
                    .build();
            usuarioRepository.save(vendedor);

            log.info("Usuarios creados: Admin y Vendedor");
        }
    }

    private void inicializarProductos() {
        if (productoRepository.count() == 0) {
            log.info("Inicializando productos por defecto...");

            List<Producto> productos = List.of(
                    // Próximos lanzamientos
                    Producto.builder()
                            .id("PROX-001")
                            .nombre("Kite - Crazy Slots #2")
                            .precio(new BigDecimal("52990"))
                            .categoria("HUNTER X HUNTER")
                            .marca("Pop Up Parade")
                            .stock(0)
                            .stockCritico(3)
                            .esProximo(true)
                            .llegadaEstimada("Octubre - Diciembre 2026")
                            .imagenes(List.of("/images/kite_1.jpg"))
                            .descripcion("Espectacular figura detallada de Kite empuñando la guadaña de su habilidad Crazy Slots. Edición limitada de alta precisión.")
                            .build(),

                    Producto.builder()
                            .id("PROX-002")
                            .nombre("Nendoroid - Shigeo Kageyama (Mob)")
                            .precio(new BigDecimal("48990"))
                            .categoria("MOB PSYCHO 100")
                            .marca("Nendoroid")
                            .stock(0)
                            .stockCritico(3)
                            .esProximo(true)
                            .llegadaEstimada("Enero - Marzo 2027")
                            .imagenes(List.of("/images/mob_1.jpg"))
                            .descripcion("Figura articulada con rostros intercambiables y efectos de energía psíquica. Incluye base de soporte y accesorios exclusivos.")
                            .build(),

                    Producto.builder()
                            .id("PROX-003")
                            .nombre("Naruto Uzumaki - Battle Ver.")
                            .precio(new BigDecimal("39990"))
                            .categoria("NARUTO SHIPPUDEN")
                            .marca("Vibration Stars")
                            .stock(0)
                            .stockCritico(3)
                            .esProximo(true)
                            .llegadaEstimada("Octubre 2026")
                            .imagenes(List.of("/images/naruto_1.jpg"))
                            .descripcion("Dinámica postura de combate con kunai en mano. Pintura de sombreado especial inspirado en el manga original.")
                            .build(),

                    // Productos disponibles
                    Producto.builder()
                            .id("FIG-001")
                            .nombre("Reshiram - Collector Edition")
                            .marca("Good Smile Company")
                            .precio(new BigDecimal("189990"))
                            .categoria("Pokemon")
                            .imagenes(List.of("/images/reshiram_1.webp", "/images/reshiram_2.webp", "/images/reshiram_3.webp", "/images/reshiram_4.webp"))
                            .destacado(true)
                            .stock(5)
                            .stockCritico(3)
                            .descripcion("Figura estática de edición limitada en PVC con detalles translúcidos elementales.")
                            .build(),

                    Producto.builder()
                            .id("FIG-002")
                            .nombre("Nendoroid Rem - Re:Zero")
                            .marca("Good Smile Company")
                            .precio(new BigDecimal("45990"))
                            .categoria("Anime")
                            .imagenes(List.of("/images/rem_1.jpeg", "/images/rem_2.png", "/images/rem_3.png", "/images/rem_accesories.png"))
                            .destacado(true)
                            .stock(2)
                            .stockCritico(3)
                            .descripcion("Figura articulada con rostros intercambiables y accesorios oficiales.")
                            .build(),

                    Producto.builder()
                            .id("FIG-003")
                            .nombre("Emilia 1/7 - Scale Figure")
                            .marca("Kadokawa")
                            .precio(new BigDecimal("145000"))
                            .categoria("Anime")
                            .imagenes(List.of("/images/emilia_1.webp", "/images/emilia_2.webp"))
                            .destacado(false)
                            .stock(8)
                            .stockCritico(3)
                            .descripcion("Estatua detallada a escala 1/7 en fino PVC con base acrílica.")
                            .build(),

                    Producto.builder()
                            .id("FIG-004")
                            .nombre("Satoru Gojo - Jujutsu Kaisen")
                            .marca("Max Factory")
                            .precio(new BigDecimal("68990"))
                            .categoria("Anime")
                            .imagenes(List.of("/images/satoru_1.jpg", "/images/satoru_2.jpg", "/images/satoru_3.jpg"))
                            .destacado(true)
                            .stock(4)
                            .stockCritico(2)
                            .descripcion("Figura articulada que permite recrear poses de expansión de dominio.")
                            .build(),

                    Producto.builder()
                            .id("FIG-005")
                            .nombre("Tanjiro Kamado Hinokami Kagura")
                            .marca("Aniplex")
                            .precio(new BigDecimal("129990"))
                            .categoria("Anime")
                            .imagenes(List.of("/images/tanjiro_1.jpg", "/images/tanjiro_2.jpg", "/images/tanjiro_3.jpg"))
                            .destacado(true)
                            .stock(1)
                            .stockCritico(3)
                            .descripcion("Estatua con efectos de fuego dinámicos y postura de combate.")
                            .build(),

                    Producto.builder()
                            .id("FIG-006")
                            .nombre("Hatsune Miku Symphony")
                            .marca("Good Smile Company")
                            .precio(new BigDecimal("159990"))
                            .categoria("Vocaloid")
                            .imagenes(List.of("/images/miku_1.jpg", "/images/miku_2.webp", "/images/miku_3.jpg"))
                            .destacado(false)
                            .stock(6)
                            .stockCritico(2)
                            .descripcion("Edición especial a escala con vestido formal y acabados de alta calidad.")
                            .build()
            );

            productoRepository.saveAll(productos);
            log.info("Productos creados: {}", productos.size());
        }
    }
}