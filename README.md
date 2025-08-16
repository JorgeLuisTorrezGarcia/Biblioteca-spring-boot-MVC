### Tutorial de spring security

## Componentes de spring security

#### 1. SecurityFilterChain:
Filtro de seguridad que se encarga de gestionar la autenticación y la autorización de las solicitudes HTTP.
#### 2. AuthenticationManager:
Manejador de autenticación que se encarga de gestionar la autenticación de los usuarios.
#### 3. UserDetailsService
#### 4. PasswordEncoder

## Anotaciones de spring security

1. @PreAuthorize
2. @PostAuthorize
3. @PreFilter
4. @PostFilter

---

# AdiminController.java

## Flujo de Autenticación y Autorización

El sistema utiliza Spring Security para gestionar el acceso. El flujo general es:

1.  Un usuario intenta acceder a una URL.
2.  Spring Security intercepta la petición.
3.  Si la URL es pública (ej. `/login`, `/register`), permite el acceso.
4.  Si la URL es protegida, verifica si el usuario está autenticado.
    *   Si no lo está, lo redirige a la página de `/login`.
5.  Una vez autenticado, Spring Security verifica si el usuario tiene el rol necesario para acceder a esa URL (ej. `ROLE_ADMIN` para `/admin/**`).
    *   Si no tiene el rol, se le niega el acceso (Error 403 - Forbidden).
    *   Si tiene el rol, se procesa la petición y se le muestra la página.



## Componentes del Backend

### Capa de Controladores (Controllers)

Los controladores son responsables de recibir las peticiones HTTP del navegador, procesarlas (a menudo delegando la lógica de negocio a los servicios) y devolver una vista (página HTML) o datos (JSON) como respuesta.


### `AdminController.java`

*   **Ubicación**: `src/main/java/com/infracoders/bibliotecasecurity/controller/AdminController.java`

#### Propósito General

Esta clase gestiona todas las peticiones web relacionadas con las funciones del administrador. Su responsabilidad es exponer endpoints (URLs) que solo los usuarios con el rol `ADMIN` pueden acceder para realizar tareas como listar usuarios, deshabilitar cuentas y ver estadísticas del sistema.

#### Anotaciones a Nivel de Clase

*   `@Controller`: Marca esta clase como un controlador de Spring MVC. Le dice al framework que esta clase contiene métodos que manejan peticiones web.
*   `@RequestMapping("/admin")`: Establece un prefijo para todas las URLs manejadas por este controlador. Esto significa que todos los endpoints definidos dentro de esta clase comenzarán con `/admin` (ej. `/admin/users`).
*   `@PreAuthorize("hasRole('ADMIN')")`: Esta es una anotación de seguridad crucial de Spring Security. Garantiza que **cualquier** petición dirigida a cualquier método de este controlador solo será permitida si el usuario autenticado tiene el rol de `ADMIN`. Si un usuario sin este rol intenta acceder, recibirá un error de "Acceso Denegado".

#### Dependencias

*   `private UserService userService;`
    *   **Inyección**: A través de `@Autowired`, Spring inyecta una instancia de `UserService`.
    *   **Función**: Sirve como puente entre el controlador y la capa de datos (la base de datos). El controlador no interactúa directamente con el repositorio, sino que le pide al `UserService` que realice las operaciones relacionadas con los usuarios (buscar, contar, modificar, etc.).

#### Métodos (Endpoints)

1.  **`listUsers(Model model)`**
    *   **URL**: `GET /admin/users`
    *   **Anotación**: `@GetMapping("/users")` mapea las peticiones HTTP GET a esta URL.
    *   **Función**: Muestra una lista de todos los usuarios registrados en el sistema.
    *   **Flujo de trabajo**:
        1.  Recibe la petición.
        2.  Llama a `userService.findAll()` para obtener una lista de todos los objetos `Users`.
        3.  Añade esta lista al objeto `Model` bajo el nombre `"users"`. El `Model` es un objeto que transporta datos desde el controlador a la vista.
        4.  Devuelve el string `"admin/users"`. Esto le indica a Spring MVC que debe renderizar la plantilla Thymeleaf ubicada en `src/main/resources/templates/admin/users.html` y pasarle el modelo con la lista de usuarios.

2.  **`disableUser(@PathVariable Long id, RedirectAttributes redirectAttributes)`**
    *   **URL**: `POST /admin/users/{id}/disable` (ej. `/admin/users/5/disable`)
    *   **Anotación**: `@PostMapping` mapea las peticiones HTTP POST, que son adecuadas para acciones que modifican datos.
    *   **Seguridad adicional**: `@PreAuthorize("hasRole('ADMIN') and #id != authentication.principal.user.id")`
        *   Esta es una regla de seguridad a nivel de método, aún más específica.
        *   Utiliza Spring Expression Language (SpEL) para añadir una condición: un administrador no puede deshabilitar su propia cuenta. Compara el `id` de la URL con el `id` del usuario que está actualmente autenticado (`authentication.principal.user.id`).
    *   **Función**: Deshabilita la cuenta de un usuario específico.
    *   **Flujo de trabajo**:
        1.  El `{id}` en la URL se captura en la variable `id` gracias a la anotación `@PathVariable`.
        2.  Se intenta (`try`) llamar a `userService.disableUser(id)`.
        3.  Si la operación tiene éxito, se añade un mensaje de éxito a `redirectAttributes`. Estos son atributos "flash", que sobreviven a una redirección y se muestran en la página de destino.
        4.  Si ocurre un error (`catch`), se añade un mensaje de error.
        5.  Devuelve `redirect:/admin/users`. Esto no renderiza una vista directamente, sino que le ordena al navegador del cliente que haga una nueva petición GET a `/admin/users`. Esto sigue el patrón Post-Redirect-Get, que previene reenvíos de formularios accidentales y permite mostrar la lista actualizada de usuarios con el mensaje de éxito o error.

3.  **`systemStats(Model model)`**
    *   **URL**: `GET /admin/system-stats`
    *   **Anotación**: `@GetMapping` mapea la petición a esta URL.
    *   **Función**: Muestra estadísticas básicas del sistema.
    *   **Flujo de trabajo**:
        1.  Llama a los métodos `userService.countUsers()` y `userService.countActiveUsers()` para obtener las estadísticas.
        2.  Añade estos valores al `Model` con los nombres `"totalUsers"` y `"activeUsers"`.
        3.  Devuelve `"admin/stats"`, lo que renderiza la plantilla en `src/main/resources/templates/admin/stats.html`.

# -------------------------------------------- 

### `RegistrationController.java`

*   **Ubicación**: `src/main/java/com/infracoders/bibliotecasecurity/controller/RegistrationController.java`

#### Propósito General

Esta clase gestiona el proceso de registro de nuevos usuarios en el sistema. A diferencia del `AdminController`, este controlador está diseñado para ser accesible al público (visitantes no autenticados), ya que los nuevos usuarios necesitan poder registrarse antes de iniciar sesión. Su responsabilidad principal es recibir los datos del formulario de registro, validarlos, crear nuevos usuarios y asignarles roles predeterminados.

#### Anotaciones a Nivel de Clase

*   `@Controller`: Marca esta clase como un controlador de Spring MVC, lo que indica que contiene métodos que manejan peticiones web.
*   No tiene `@RequestMapping` a nivel de clase, lo que significa que los métodos definirán sus propias rutas completas, sin un prefijo común.
*   No tiene anotaciones de seguridad a nivel de clase, porque los endpoints de registro deben ser accesibles para todos los visitantes.

#### Dependencias

*   `private UserService userService;`
    *   **Inyección**: A través de `@Autowired`, Spring inyecta una instancia de `UserService`.
    *   **Función**: Utilizado para guardar el nuevo usuario en la base de datos.

*   `private PasswordEncoder passwordEncoder;`
    *   **Inyección**: A través de `@Autowired`, Spring inyecta una instancia de `PasswordEncoder`.
    *   **Función**: Encripta la contraseña del usuario antes de guardarla en la base de datos, una práctica esencial para la seguridad.

#### Métodos (Endpoints)

1.  **`registerUserAccount(@ModelAttribute("user") @Valid UserRegistrationDto userDto, BindingResult result, Model model, RedirectAttributes redirectAttributes)`**
    *   **URL**: `POST /register`
    *   **Anotación**: `@PostMapping("/register")` mapea las peticiones HTTP POST a esta URL.
    *   **Función**: Procesa el formulario de registro enviado por un nuevo usuario.
    *   **Parámetros**:
        *   `@ModelAttribute("user") @Valid UserRegistrationDto userDto`:
            *   `@ModelAttribute("user")` vincula el objeto de formulario enviado al método con el nombre "user" en la vista.
            *   `@Valid` activa la validación del objeto basada en las anotaciones de validación (como `@NotBlank`, `@Email`, etc.).
            *   `UserRegistrationDto` es una clase que contiene campos para el nombre de usuario, contraseña y correo electrónico del nuevo usuario.
        *   `BindingResult result`: Contiene los resultados de la validación (errores).
        *   `Model model`: Permite pasar datos a la vista.
        *   `RedirectAttributes redirectAttributes`: Almacena atributos que sobreviven a una redirección.

    *   **Flujo de trabajo**:
        1.  Si `result.hasErrors()` es verdadero, significa que hubo errores de validación (por ejemplo, el nombre de usuario está vacío o el correo electrónico no tiene el formato correcto). En este caso, se devuelve `"register"` para volver a mostrar el formulario con los mensajes de error.

        2.  Si no hay errores, se procede a crear un nuevo usuario:
            *   Se crea una instancia de `Users`.
            *   Se establece el nombre de usuario, la contraseña (encriptada) y el correo electrónico.
            *   Se activa la cuenta (`setEnabled(true)`).
            *   Se crea un conjunto de roles y se añade el rol `READER` como predeterminado.
            *   Se guarda el usuario mediante `userService.saveUser(user)`.

        3.  Si todo sale bien, se añade un mensaje de éxito a `redirectAttributes` y se redirige al usuario a la página de inicio de sesión (`redirect:/login`).

        4.  Si ocurre alguna excepción (por ejemplo, si el nombre de usuario ya existe), se captura en el bloque `catch`, se añade un mensaje de error al modelo y se vuelve a mostrar el formulario de registro.

#### Consideraciones de Seguridad

*   **Encriptación de Contraseñas**: Utiliza `passwordEncoder.encode(userDto.getPassword())` para encriptar la contraseña antes de guardarla. Esto es crucial para la seguridad, ya que almacenar contraseñas en texto plano es una grave vulnerabilidad.

*   **Validación**: El uso de `@Valid` con las anotaciones de validación en `UserRegistrationDto` asegura que los datos del usuario cumplan con ciertos criterios (como longitud mínima de contraseña, formato de correo electrónico válido, etc.) antes de procesarlos.

*   **Manejo de Errores**: Captura excepciones y proporciona mensajes de error significativos en lugar de exponer detalles técnicos que podrían ser explotados.

*   **Asignación de Roles**: Asigna automáticamente el rol `READER` a los nuevos usuarios. Esto implementa el principio de "privilegio mínimo", garantizando que los nuevos usuarios solo tengan acceso a las funcionalidades básicas.

#### Integración con Otras Capas

*   **Capa de Vista**: Renderiza la plantilla `register.html` para mostrar el formulario y los mensajes de error o éxito.

*   **Capa de Servicio**: Utiliza `UserService` para guardar el nuevo usuario.

*   **Capa de Seguridad**: Utiliza `PasswordEncoder` para la encriptación, y crea usuarios con roles específicos que Spring Security utilizará para la autorización.

---

### `SecurityConfig.java`

*   **Ubicación**: `src/main/java/com/infracoders/bibliotecasecurity/security/SecurityConfig.java`

#### Propósito General

Esta clase es el núcleo de la configuración de seguridad de la aplicación. Define cómo se debe proteger la aplicación, qué URLs son accesibles y por quién, cómo se autentican los usuarios, y cómo se manejan los distintos escenarios de seguridad. Es el punto central de configuración para Spring Security.

#### Anotaciones a Nivel de Clase

*   `@Configuration`: Indica que esta clase contiene métodos `@Bean` que crean objetos que Spring debe gestionar. Es una clase de configuración para Spring.
    
*   `@EnableWebSecurity`: Activa Spring Security para la aplicación web. Habilita el filtro de seguridad que intercepta todas las peticiones HTTP.
    
*   `@EnableMethodSecurity`: Permite la seguridad a nivel de método utilizando anotaciones como `@PreAuthorize`, `@PostAuthorize`, etc. Esto es crucial para la autorización basada en expresiones en los métodos individuales.

#### Dependencias

*   `private CustomUserDetailsService userDetailsService;`
    *   **Inyección**: A través de `@Autowired`, Spring inyecta una instancia del servicio personalizado de detalles de usuario.
    *   **Función**: Este servicio es responsable de cargar datos de usuario específicos de la aplicación desde la base de datos cuando Spring Security necesita verificar un usuario durante la autenticación.

*   `private CustomAuthenticationEntryPoint authenticationEntryPoint;`
    *   **Inyección**: A través de `@Autowired`.
    *   **Función**: Maneja el comportamiento cuando un usuario no autenticado intenta acceder a un recurso protegido. Personaliza la respuesta en caso de errores de autenticación.

#### Métodos (Beans)

1.  **`passwordEncoder()`**
    *   **Anotación**: `@Bean` indica que el resultado de este método debe ser registrado como un bean en el contexto de Spring.
    *   **Función**: Crea y configura un codificador de contraseñas BCrypt con una fuerza de 12, que determina cuántas iteraciones del algoritmo de hash se realizan (más iteraciones = más seguridad, pero más lento).
    *   **Uso**: Este bean es utilizado para encriptar contraseñas cuando los usuarios se registran, y para verificarlas cuando los usuarios intentan iniciar sesión.

2.  **`authenticationManager(AuthenticationConfiguration authConfig)`**
    *   **Anotación**: `@Bean` registra el resultado como un bean en el contexto de Spring.
    *   **Función**: Proporciona un `AuthenticationManager` que Spring Security utiliza para procesar solicitudes de autenticación.
    *   **Uso**: Este bean es fundamental para el proceso de autenticación, gestionando cómo se verifica la identidad de un usuario.

3.  **`filterChain(HttpSecurity http)`**
    *   **Anotación**: `@Bean` registra el resultado como un bean en el contexto de Spring.
    *   **Función**: Configura el filtro de seguridad principal de Spring Security, definiendo reglas para todas las solicitudes HTTP.
    *   **Configuración**:
        *   **CSRF (Cross-Site Request Forgery)**:
            *   Utiliza `CookieCsrfTokenRepository.withHttpOnlyFalse()` para almacenar el token CSRF en una cookie.
            *   Excluye las rutas `/api/**` de la protección CSRF, lo que es común para APIs RESTful que utilizan otros mecanismos de seguridad.
        
        *   **Autorización de Peticiones HTTP**:
            *   Define qué URLs son accesibles y por quién:
                *   URLs públicas (accesibles para todos): `/`, `/home`, `/register`, `/login`, `/css/**`, `/js/**`, `/h2-console/**`.
                *   URLs de API pública: `/api/auth/login`, `/api/auth/register` (solo POST).
                *   URLs protegidas por rol: 
                    *   `/admin/**` - Solo usuarios con rol `ADMIN`.
                    *   `/librarian/**` - Usuarios con roles `LIBRARIAN` o `ADMIN`.
                    *   `/reader/**` - Usuarios con roles `READER`, `LIBRARIAN` o `ADMIN`.
                *   URLs de API protegidas por rol:
                    *   `/api/admin/**` - Solo usuarios con rol `ADMIN`.
                    *   `/api/librarian/**` - Usuarios con roles `LIBRARIAN` o `ADMIN`.
                *   Cualquier otra URL requiere autenticación (el usuario debe estar logueado).
        
        *   **Configuración de Login por Formulario**:
            *   Define `/login` como la página de inicio de sesión.
            *   Redirige a `/dashboard` tras un inicio de sesión exitoso.
            *   Redirige a `/login?error=true` si el inicio de sesión falla.
            *   Permite acceso público a estas URLs relacionadas con el inicio de sesión.
        
        *   **Configuración de Logout**:
            *   Define `/logout` como la URL para cerrar sesión.
            *   Redirige a `/login?logout=true` tras cerrar sesión.
            *   Invalida la sesión HTTP y elimina la cookie `JSESSIONID`.
            *   Permite acceso público a la funcionalidad de cierre de sesión.
        
        *   **Manejo de Excepciones de Autenticación**:
            *   Utiliza el `CustomAuthenticationEntryPoint` personalizado para manejar intentos de acceso no autorizados.

#### Consideraciones de Seguridad

*   **Protección CSRF**: Implementa protección contra ataques CSRF para las páginas web, excluyendo las APIs RESTful.
    
*   **Encriptación Fuerte de Contraseñas**: Utiliza BCrypt con un factor de trabajo de 12, ofreciendo un buen equilibrio entre seguridad y rendimiento.
    
*   **Autorización Granular**: Define reglas de autorización detalladas basadas en roles, siguiendo el principio del menor privilegio.
    
*   **Manejo Personalizado de Errores**: Utiliza puntos de entrada personalizados para proporcionar respuestas de error apropiadas y mantener una buena experiencia de usuario.
    
*   **Seguridad para la Consola H2**: Permite acceso a la consola H2 para desarrollo, pero sería recomendable deshabilitar esto en producción.

#### Integración con Otras Capas

*   **Capa de Servicio**: Integra con `CustomUserDetailsService` para cargar información de usuario.
    
*   **Capa de Controlador**: Define qué endpoints en los controladores son accesibles y por quién.
    
*   **Capa de Presentación**: Configura la experiencia de inicio y cierre de sesión para la interfaz de usuario.

---

### `UserServiceImpl.java`

*   **Ubicación**: `src/main/java/com/infracoders/bibliotecasecurity/service/UserServiceImpl.java`

#### Propósito General

Esta clase implementa la interfaz `UserService` y contiene la lógica de negocio para las operaciones relacionadas con los usuarios. Actúa como una capa intermedia entre los controladores y el `UserRepository`, abstrayendo la lógica de acceso a datos y permitiendo la adición de reglas de negocio. Su función es gestionar la creación, recuperación, modificación y conteo de usuarios.

#### Anotaciones a Nivel de Clase

*   `@Service`: Indica que esta clase es un bean de servicio de Spring. Esto permite que Spring la detecte y la inyecte en otras clases (como los controladores) que la necesiten.

#### Dependencias

*   `private UserRepository userRepository;`
    *   **Inyección**: A través de `@Autowired`, Spring inyecta una instancia de `UserRepository`.
    *   **Función**: Proporciona los métodos necesarios para interactuar con la base de datos y realizar operaciones CRUD (Crear, Leer, Actualizar, Eliminar) en la entidad `Users`.

#### Métodos

1.  **`findAll()`**
    *   **Función**: Devuelve una lista de todos los usuarios registrados en el sistema.
    *   **Flujo de trabajo**:
        1.  Llama a `userRepository.findAll()`, que devuelve un `Iterable` de usuarios.
        2.  Convierte el `Iterable` a un `List` utilizando un Stream.

2.  **`findById(Long id)`**
    *   **Función**: Busca y devuelve un usuario por su ID.
    *   **Flujo de trabajo**:
        1.  Utiliza `userRepository.findById(id)`.
        2.  Si no se encuentra un usuario, lanza una `RuntimeException` con un mensaje claro. Esto evita que el resto de la aplicación tenga que manejar nulos.

3.  **`disableUser(Long id)`**
    *   **Anotación**: `@Transactional` asegura que la operación se ejecute dentro de una transacción de base de datos. Si algo falla, todos los cambios se revierten, manteniendo la consistencia de los datos.
    *   **Función**: Deshabilita la cuenta de un usuario, impidiendo que pueda iniciar sesión.
    *   **Flujo de trabajo**:
        1.  Busca al usuario por su ID usando el método `findById`.
        2.  Cambia el estado del usuario a deshabilitado (`user.setEnabled(false)`).
        3.  Guarda el usuario actualizado en la base de datos con `userRepository.save(user)`.

4.  **`countUsers()`**
    *   **Función**: Devuelve el número total de usuarios registrados.
    *   **Flujo de trabajo**: Llama directamente a `userRepository.count()`.

5.  **`countActiveUsers()`**
    *   **Función**: Devuelve el número de usuarios que tienen su cuenta habilitada (`isEnabled` es `true`).
    *   **Flujo de trabajo**:
        1.  Obtiene todos los usuarios.
        2.  Utiliza un Stream para filtrar la lista, manteniendo solo los usuarios activos.
        3.  Cuenta el número de elementos en el Stream filtrado.

6.  **`saveUser(Users user)`**
    *   **Anotación**: `@Transactional` para garantizar la consistencia de los datos.
    *   **Función**: Guarda un nuevo usuario o actualiza uno existente en la base de datos.
    *   **Flujo de trabajo**: Delega la operación de guardado directamente a `userRepository.save(user)`.

#### Integración con Otras Capas

*   **Capa de Controlador**: Los controladores (`AdminController`, `RegistrationController`) inyectan `UserService` para ejecutar operaciones de negocio sin tener que conocer los detalles de la persistencia de datos.
*   **Capa de Repositorio**: `UserServiceImpl` utiliza `UserRepository` para todas las interacciones con la base de datos, actuando como un intermediario que puede añadir lógica de negocio adicional.
*   **Capa de Seguridad**: Aunque no interactúa directamente con `SecurityConfig`, los datos que maneja (como el estado `enabled` de un usuario) son cruciales para el proceso de autenticación gestionado por `CustomUserDetailsService`.

---

## Componentes de la Interfaz de Usuario

### Vistas de Administración

#### `users.html`

*   **Ubicación**: `src/main/resources/templates/admin/users.html`

#### Propósito General

Esta vista proporciona una interfaz gráfica para que los administradores gestionen los usuarios del sistema. Permite ver un listado de todos los usuarios registrados, sus roles y estados (activo/inactivo), así como realizar acciones administrativas como deshabilitar cuentas.

#### Tecnologías Utilizadas

*   **Thymeleaf**: Motor de plantillas para generar HTML dinámico del lado del servidor. Los atributos con prefijo `th:` indican procesamiento por Thymeleaf.
*   **Bootstrap 5**: Framework CSS para diseño responsive y componentes de interfaz preconstruidos.
*   **Bootstrap Icons**: Biblioteca de iconos para mejorar la experiencia visual.
*   **JavaScript**: Para funcionalidad del lado del cliente, como la búsqueda dinámica de usuarios.

#### Estructura y Componentes

1.  **Barra de Navegación**:
    *   Proporciona enlaces a otras secciones administrativas (Dashboard, Usuarios, Estadísticas).
    *   Incluye un botón de cierre de sesión para salir del sistema.
    *   Es responsive gracias a las clases de Bootstrap.

2.  **Sección de Cabecera**:
    *   Título principal y descripción de la página.
    *   Alertas dinámicas (`th:if="${success}"` y `th:if="${error}"`) que muestran mensajes de retroalimentación basados en los atributos flash.

3.  **Tabla de Usuarios**:
    *   Encapsulada en un componente `card` de Bootstrap para organización visual.
    *   Incluye una barra de búsqueda para filtrar usuarios dinámicamente mediante JavaScript.
    *   Muestra información detallada de cada usuario:
        *   ID, nombre de usuario, email.
        *   Roles mostrados como badges con colores diferenciados según el rol.
        *   Estado (activo/inactivo) con iconos indicativos.
        *   Botones de acción (deshabilitar cuenta) solo para cuentas activas.
    *   Manejo de lista vacía con un mensaje informativo cuando no hay usuarios.
    *   Contador de usuarios en el pie de la tabla.

4.  **Acciones**:
    *   Formulario para deshabilitar usuarios con confirmación mediante JavaScript.
    *   El formulario realiza una petición POST a la URL `/admin/users/{id}/disable`, que es manejada por el método `disableUser` en `AdminController`.
    *   Incluye medidas de seguridad como confirmar la acción antes de ejecutarla.

5.  **Pie de Página**:
    *   Información del sistema y derechos de autor.

#### Integración con el Backend

*   **Controlador**: La vista recibe datos del método `listUsers` en `AdminController`, que añade la lista de usuarios al modelo.
*   **Datos Dinámicos**:
    *   `${users}`: Lista de objetos `Users` pasada desde el controlador.
    *   `${success}` y `${error}`: Mensajes flash para notificaciones.
*   **Iteración**: `th:each="user : ${users}"` recorre la lista de usuarios para generar las filas de la tabla.
*   **Condicionales**: 
    *   `th:if="${user.enabled}"` muestra contenido diferente según el estado del usuario.
    *   `th:if="${#lists.isEmpty(users)}"` maneja el caso de una lista vacía.

#### Aspectos de Diseño y UX

*   **Diseño Responsive**: Adapta la interfaz a diferentes tamaños de pantalla.
*   **Feedback Visual**:
    *   Colores diferenciados para los roles (rojo para ADMIN, azul para LIBRARIAN, verde para READER).
    *   Iconos de estado (checkmark verde para activo, X roja para inactivo).
    *   Alertas para notificar el resultado de las operaciones.
*   **Interactividad**:
    *   Búsqueda en tiempo real que filtra la tabla sin recargar la página.
    *   Confirmación antes de acciones destructivas (deshabilitar usuario).
    *   Filas con efecto "hover" para mejorar la navegabilidad.

#### Aspectos de Seguridad

*   **Protección CSRF**: Los formularios POST incluyen automáticamente un token CSRF gracias a la integración de Thymeleaf con Spring Security.
*   **Restricción de Acceso**: La URL `/admin/users` está protegida a nivel de controlador con `@PreAuthorize("hasRole('ADMIN')")`.
*   **Validación en Formularios**: Confirmación antes de enviar solicitudes que modifican datos.
*   **Mensajes de Error Seguros**: No expone información sensible en los mensajes de error mostrados al usuario.

Esta vista es un componente crucial para la gestión de usuarios, proporcionando una interfaz intuitiva para los administradores y asegurando que solo los usuarios con los permisos adecuados puedan realizar acciones administrativas.

Esta clase es fundamental para comprender el modelo de seguridad de la aplicación, ya que define cómo se protegen los recursos, cómo se maneja la autenticación y cómo se aplican las reglas de autorización.

# -------------------------------------------

