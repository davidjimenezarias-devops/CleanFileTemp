# 🧹 CleanFileTemp v3.0

Utilidad de escritorio para **Windows** desarrollada en **Java (Swing + NIO.2)** bajo principios de arquitectura limpia (**SOLID**) para limpiar de forma rápida, segura y controlada directorios temporales y cachés del sistema.

---

## ✨ Características Principales

* **Selección modular de ubicaciones:** Permite limpiar de forma independiente o conjunta:
    * Temporales de Usuario (`%TEMP%`)
    * Temporales del Sistema (`C:\Windows\Temp`)
    * Caché de Windows Update (`SoftwareDistribution\Download`)
    * Archivos Prefetch (`C:\Windows\Prefetch`)
    * Caché de Miniaturas del Explorador de Windows
* **Detección inteligente de privilegios:** Identifica automáticamente si la aplicación se ejecuta con permisos de **Administrador** o en modo usuario normal, gestionando sin bloqueos (`AccessDeniedException`) los archivos protegidos o en uso por el sistema operativo.
* **Métricas en tiempo real:** Calcula el conteo exacto de archivos eliminados, omitidos y el **espacio total recuperado (B / KB / MB / GB)**.
* **Interfaz fluida y moderna:** Construida con tema **Nimbus**, consola oscura de logs y ejecución asíncrona en segundo plano (`SwingWorker`) con barra de progreso para evitar congelamientos de pantalla.

---

## 🏗️ Arquitectura del Proyecto (SOLID)

El proyecto está desacoplado en capas con responsabilidad única para facilitar su mantenimiento y escalabilidad:

* `model/`: Objetos de transferencia inmutables (`ResultadoLimpieza`) y enumeraciones de configuración de rutas (`RutaLimpieza`).
* `service/`: Contrato de negocio (`ILimpiadorService`) e implementación concreta basada en la API moderna `java.nio.file` (`WindowsTempLimpiadorService`).
* `ui/`: Interfaz gráfica construida con Java Swing (`VentanaPrincipal`).
* `resources/`: Iconografía corporativa interna (`CleanFileTemp.png` / `CleanFileTemp.ico`).
* `App.java`: Punto de entrada (*Composition Root*) e inyección de dependencias.

---

## 🚀 Cómo compilar y ejecutar

### Requisitos
* **Java JDK 17** o superior.
* Sistema operativo **Windows** (recomendado ejecutar como Administrador para limpiar rutas protegidas del sistema).

### Ejecución desde terminal
```powershell
javac -d bin -sourcepath src src/App.java
Copy-Item -Path src/resources -Destination bin/resources -Recurse -Force
java -cp bin App
```

### Empaquetado como instalador nativo (`.msi` / `.exe`)
```powershell
jar cfe CleanFileTemp.jar App -C bin .
jpackage --type msi --input dist-jar --name CleanFileTemp --main-jar CleanFileTemp.jar --main-class App --app-version 3.0.0 --icon src/resources/CleanFileTemp.ico --win-dir-chooser --win-menu --win-shortcut --win-shortcut-prompt --dest dist-installer
```

---

## 👤 Autor

**David Jiménez Arias**
* [GitHub: davidjimenezarias-devops](https://github.com)
