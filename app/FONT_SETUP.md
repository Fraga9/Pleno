# Google Sans Flex Variable Font

## Instrucciones para Descargar

1. Visita: https://fonts.google.com/specimen/Google+Sans+Flex
2. Haz clic en "Download family"
3. Extrae el archivo ZIP descargado
4. Busca el archivo `GoogleSansFlex-VariableFont_wdth,wght.ttf` o similar
5. Renómbralo a `google_sans_flex_variable.ttf`
6. Colócalo en esta carpeta: `app/src/main/res/font/`

## Archivo Necesario
- `google_sans_flex_variable.ttf` (variable font con weights y widths ajustables)

## Uso en la App
Este font se usa en `core/theme/Type.kt` con `FontVariation.Settings` para control preciso de pesos:
- Normal: 400
- Medium: 500
- Bold: 700

La fuente es crítica para el diseño expresivo de Material 3 con números grandes (72-96sp) en el dashboard.
