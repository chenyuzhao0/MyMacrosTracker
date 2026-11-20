# Diseño MyMacrosTracker

## Alcance cerrado

### Fase inicial:

- Notificaciones de recordatorio
- El usuario escribe el nombre de un alimento en un buscador, la app consulta Open Food Facts en
  segundo plano y muestra los resultados.
- Listar las comidas con sus respectivos macronutrientes con RecyclerView y que cada fila muestra
  también la imagen descargada del servidor.
- Acceso a más información de cada comida si no se tiene muy claro qué incluye.
- Capacidad para poder compartir el resumen de macros de un alimento en gmail atraves de
  Intent.ACTION_SEND.

### Fuera del MVP (fase 2):

- Todos los datos de las comidas se insertarán en la base de datos.
- Sacar fotos
- Registro de macronutrientes
- Inicio de sesión con opción de mantener al usuario en la sesión
- Navegación offline

## Contrato real de la API y casos borde

- El endpoint que voy a usar será el de cgi/search.pl
- Mi app tendrá parámetros dinámicos, responderá el servidor en formato json, el limite de
  resultados por petición será 20 y solo devolverá el nombre del proudcto, marca, foto y los
  macronutrientes.

- product_name: Comida
- brands: Marca
- image_small_url: Foto
- nutriments: Información Nutricional
    - energy-kcal_100g: kcal/100g
    - proteins_100g: proteina/100g
    - carbohydrates_100g: carbohidratos/100g
    - fat_100g: grasas/100g

- En caso de que algún campo no esté asignado o que directamente no esté, pues informarle al usuario
  que un campo no se ha podido completar y que puede introducirlo personalmente.

## Mapa de pantallas y modelo de datos

- Pantalla que muestran los macronutrientes de la lista y con un buscador.
- Pantalla para ver información de algunos alimentos en detalle.

## Trade-offs técnicos explícitos

- RecyclerView frente a ListView porque es la lista que se usa actualmente y que además es la que
  mejor rendimiento le proporciona al usuario aunque tenga más código inicial.
- HttpURLConnection + ExecutorService para aprender cómo funciona HTTP por debajo frente a Retrofit
  aunque me cueste más trabajo.
- Glide frente a BitmapFactory para procurar no saturar la RAM ni cruzar filas pero tendré que
  añadir una librería externa.
- ViewBinding frente a findViewById para detectar tipos erróneos al compilar aunque tenga que
  activarlo en Gradle.

