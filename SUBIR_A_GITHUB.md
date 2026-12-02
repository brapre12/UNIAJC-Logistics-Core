# Subir UNIAJC Logistics Core al repositorio existente

Este proyecto no incluye la carpeta `.git` dentro del ZIP. Para conservar el remoto y la configuración de Git que ya tienes en tu equipo:

1. Haz una copia de seguridad de tu carpeta actual del proyecto.
2. Extrae el contenido de este ZIP encima de tu carpeta local `uniajc-logistics-core` y acepta reemplazar los archivos. **No borres la carpeta oculta `.git`.**
3. Abre PowerShell o la terminal en la carpeta del proyecto.
4. Ejecuta:

```powershell
# Comprueba que sigues dentro del repositorio correcto
git status
git remote -v

# Verifica el proyecto antes de subirlo
mvn clean test

# Si las pruebas pasan, registra los cambios
git add -A
git commit -m "fix: completa validación, estrategia y documentación UML"

# Sube a la rama configurada en tu repositorio
git push
```

Si `git push` indica que la rama todavía no tiene upstream, consulta tu rama actual y configura el seguimiento una sola vez:

```powershell
git branch --show-current
git push -u origin HEAD
```

Para abrir la aplicación JavaFX:

```powershell
mvn javafx:run
```

No ejecutes `git remote add origin` si `git remote -v` ya muestra el repositorio correcto. Así evitas duplicar o reemplazar el remoto que ya tienes configurado.
