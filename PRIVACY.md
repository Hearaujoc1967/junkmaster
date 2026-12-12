# Privacidad de JunkMaster

La app no declara el permiso de internet, no tiene publicidad ni analítica y no envía nada automáticamente.

## Datos guardados en el teléfono (almacenamiento privado de la app)
- Último resultado de escaneo (`last_result.json`): nombres, **rutas completas** y tamaños de los archivos encontrados
- Registro de borrados: fecha, ruta, tamaño, regla y resultado
- Registro del último cierre inesperado
- Resúmenes de escaneo y limpieza, sin rutas
- Preferencias y lista de rutas excluidas

No se incluyen en copias de seguridad de Android (`allowBackup=false`) y se borran al desinstalar la app.

## Informe de diagnóstico
Solo sale del teléfono si usted pulsa Copiar o Compartir. Se anonimizan rutas, nombres de archivo y paquetes; revíselo antes de enviarlo. Al generarlo se crea y borra un archivo temporal de 1 byte.

## Permisos
- Acceso a todos los archivos y lectura de medios: buscar archivos
- Acceso de uso y consulta de apps: tamaño de caché y residuos de apps desinstaladas
- Notificaciones y servicio en primer plano: continuar el escaneo en segundo plano
- Shizuku: limpieza profunda

## Borrado
Lo borrado no se puede recuperar.
