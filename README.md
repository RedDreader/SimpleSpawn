# SimpleSpawn - Плагин спавна для Paper 1.21.11

Простой плагин с командами спавна и защитой зоны.

## Команды

- `/setspawn` — установить точку спавна (нужно право `simplespawn.setspawn`, по умолчанию op)
- `/delspawn` — удалить точку спавна (право `simplespawn.delspawn`)
- `/spawn` — телепортироваться на спавн (право `simplespawn.spawn`, по умолчанию true)

## Поведение

- При перезаходе игрок остаётся там, где был (ничего не телепортирует).
- При смерти: если у игрока есть личная точка респавна (кровать/якорь) — респавн туда. Если нет — на установленный спавн.

## Защита

Центр зоны — точка спавна. Размер настраивается в `config.yml` (radius-x/y/z).

В зоне:
- Нельзя ломать блоки (игроки, мобы, TNT, взрывы и т.д.)
- Нельзя взаимодействовать с блоками и сущностями
- Нельзя ставить блоки

Право `simplespawn.bypass` (по умолчанию op) игнорирует защиту.

## Конфиг

Находится в `plugins/SimpleSpawn/config.yml` после первого запуска.

```yaml
protection:
  enabled: true
  radius-x: 16
  radius-y: 16
  radius-z: 16
```

## Сборка

1. Установите JDK 21.
2. Используйте Maven или Gradle с зависимостью Paper API.

Пример `pom.xml` (создайте в корне проекта):

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <groupId>com.simplespawn</groupId>
    <artifactId>SimpleSpawn</artifactId>
    <version>1.0.0</version>
    <packaging>jar</packaging>

    <properties>
        <maven.compiler.source>21</maven.compiler.source>
        <maven.compiler.target>21</maven.compiler.target>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
    </properties>

    <repositories>
        <repository>
            <id>papermc</id>
            <url>https://repo.papermc.io/repository/maven-public/</url>
        </repository>
    </repositories>

    <dependencies>
        <dependency>
            <groupId>io.papermc.paper</groupId>
            <artifactId>paper-api</artifactId>
            <version>1.21.11-R0.1-SNAPSHOT</version>
            <scope>provided</scope>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-compiler-plugin</artifactId>
                <version>3.13.0</version>
            </plugin>
        </plugins>
    </build>
</project>
```

Затем выполните `mvn package` и возьмите jar из `target/`.

Или используйте любой Paper плагин-шаблон (например, paperweight-userdev).

## Установка

Положите скомпилированный `.jar` в папку `plugins` сервера Paper 1.21.11 и перезапустите.
