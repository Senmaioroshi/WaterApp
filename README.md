<img width="412" height="929" alt="image" src="https://github.com/user-attachments/assets/de0d229d-a3c2-44bb-8988-2ef8445dde75" />


• MainActivity.java — основная логика: обработка нажатий на карточки объемов (125/250/500 мл), расчет прогресса и управление состоянием UI.

• activity_main.xml — верстка главного экрана: карточка прогресса (header_card), кнопки быстрого добавления с эмодзи и список истории.

• colors.xml — конфигурация фирменной палитры приложения (pink_primary, pink_light, pink_bg).

• themes.xml — настройка стилей Material 3, скруглений карточек и цветовых акцентов.

• bottom_nav_menu.xml — описание структуры нижней навигации приложения.

Установка и запуск

1.Клонируйте репозиторий: git clone https://github.com/vash-login/WaterApp.git

2.Откройте проект в Android Studio:
Выберите File > Open и укажите папку WaterApp.

3.Синхронизируйте Gradle:
Нажмите Sync Project with Gradle Files (загрузятся Material 3, Room, WorkManager).

4.Запустите приложение:
Выберите эмулятор или реальное устройство и нажмите Run.
