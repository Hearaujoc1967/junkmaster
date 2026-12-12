# JunkMaster (español)

Limpiador de archivos basura para Android, con funciones profundas mediante Shizuku.
Versión modificada de dingding1024/junkmaster: traducida al español, con escaneo en segundo plano y último resultado guardado. Licencia Apache 2.0 (ver LICENSE y NOTICE).

**Advertencia:** lo que se borra no se puede recuperar. No hay papelera.

## Requisitos
- Android 8.0 o superior
- Permiso de acceso a todos los archivos
- Opcional: Shizuku, para la limpieza profunda
- La app no tiene permiso de internet

## Qué limpia
- Seguro: temporales, miniaturas, carpetas vacías, registros de fallos y, con Shizuku, caché de apps
- Con confirmación: residuos de apps desinstaladas, adjuntos de chats y registros del sistema
- Solo informa: descargas grandes, APK antiguos y archivos grandes
- Protegido: fotos de la cámara, bases de datos y datos privados

## Compilar desde Termux
El script instala los paquetes que falten y el SDK de Android, y acepta sus licencias.

~~~bash
pkg install -y git
git clone https://github.com/Hearaujoc1967/junkmaster.git ~/junkmaster
cd ~/junkmaster
bash preparar_termux.sh
./gradlew assembleDebug
~~~

El APK queda en `app/build/outputs/apk/debug/app-debug.apk`.

## Pruebas
~~~bash
./gradlew testDebugUnitTest
~~~

## Shizuku
Active la depuración inalámbrica, inicie Shizuku y conceda el permiso dentro de la app. Debe iniciarlo de nuevo tras reiniciar el teléfono. Ver README.txt.
