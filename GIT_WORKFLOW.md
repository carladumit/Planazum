# Guía rápida de trabajo con Git y GitHub

## 1. Clonar el repositorio (solo la primera vez)

Cada colaborador descarga el proyecto en su ordenador:

```bash
git clone URL_DEL_REPOSITORIO
cd nombre-proyecto
```

## 2. Crear una rama para cada tarea

Antes de empezar cualquier trabajo, actualizar `main`:

```bash
git checkout main
git pull origin main
```

Crear una rama nueva a partir de `main`:

```bash
git checkout -b feature/login
```

**Importante:** crear siempre las ramas desde `main` actualizado, nunca desde otra rama de desarrollo.

### Convención de nombres

- `feature/login`: nuevas funcionalidades.
- `fix/navbar-error`: corrección de errores.
- `refactor/database`: mejoras de estructura.
- `docs/readme`: documentación.

## 3. Trabajar y guardar los cambios

Guardar los avances mediante commits pequeños y descriptivos:

```bash
git add .
git commit -m "feat: add login functionality"
```

Prefijos recomendados:

| Prefijo | Uso |
|---|---|
| `feat:` | Nueva funcionalidad |
| `fix:` | Corrección de errores |
| `refactor:` | Mejora del código |
| `docs:` | Documentación |
| `style:` | Estilos y formato |
| `test:` | Pruebas |

## 4. Subir la rama a GitHub

```bash
git push -u origin feature/login
```

El parámetro `-u` establece la relación con la rama remota. En los siguientes envíos bastará con ejecutar:

```bash
git push
```

## 5. Crear un Pull Request (PR)

Desde GitHub:

1. Entrar en el repositorio.
2. Seleccionar **Compare & pull request**.
3. Comprobar que la rama de origen es la de trabajo y la de destino es `main`.
4. Describir brevemente los cambios realizados.
5. Solicitar la revisión del compañero.

El compañero revisa el código, deja comentarios si es necesario y aprueba los cambios.

## 6. Hacer merge

Una vez revisado y comprobado que todo funciona:

- Integrar el PR en `main` desde GitHub.
- Comprobar que la integración se ha completado correctamente.
- Eliminar la rama de desarrollo remota (GitHub permite hacerlo directamente desde el PR).

## 7. Actualizar el repositorio local

Después del merge, ambos colaboradores ejecutan:

```bash
git checkout main
git pull origin main
```

Eliminar la rama local que ya se ha integrado:

```bash
git branch -d feature/login
```

Limpiar referencias a ramas remotas eliminadas:

```bash
git fetch --prune
```

**Recomendación:** activar en GitHub la opción `Settings > General > Pull Requests > Automatically delete head branches` para eliminar automáticamente las ramas remotas después del merge.

---

# Trabajar sobre la rama de otro colaborador

Si necesitas descargar y probar una funcionalidad que todavía no se ha integrado en `main`, puedes hacerlo sin modificar la rama original.

### Desde Android Studio/IntelliJ

1. Abrir el proyecto.
2. Ir a `Git > Fetch`.
3. Abrir el selector de ramas (esquina inferior derecha).
4. Buscar `Remote Branches`.
5. Seleccionar `origin/feature/new-dashboard`.
6. Pulsar `Checkout`.

El IDE creará una rama local asociada a la remota.

Cuando termines de probarla, puedes volver a tu rama:

```bash
git checkout main
```

---

# Problemas habituales y soluciones

## 1. Crear una rama a partir de otra rama de desarrollo

**Problema:** crear una nueva rama desde otra que contiene commits pendientes de integrar en `main`.

Esto provoca que la nueva rama herede también esos commits y que aparezcan cambios ajenos a la tarea en su Pull Request.

**Prevención:** crear siempre las ramas desde `main` actualizado:

```bash
git checkout main
git pull origin main
git checkout -b feature/new-task
```

**Solución si ya ha ocurrido:**

1. Crear una rama limpia desde `main` actualizado.
2. Recuperar únicamente los commits propios mediante `cherry-pick`.

```bash
git checkout main
git pull origin main
git checkout -b feature/new-task-clean
git cherry-pick HASH_DEL_COMMIT
```

3. Comprobar que la nueva rama contiene únicamente los cambios deseados.
4. Subirla a GitHub y crear un nuevo PR:

Si hay varios commits, aplicar `cherry-pick` a cada uno en el orden correspondiente. No utilizar `push --force` sobre ramas compartidas sin coordinarlo.

## 2. Cambios sin guardar al cambiar de rama

**Problema:** intentar cambiar de rama cuando existen modificaciones locales que todavía no se han guardado.

**Solución:** guardar los cambios mediante un commit o utilizar `stash` temporalmente:

```bash
git stash
```

Recuperarlos posteriormente:

```bash
git stash pop
```

---

# Flujo habitual del proyecto

El procedimiento que seguiremos para cada tarea será:

1. **Colaborador A:** desarrolla una funcionalidad en una rama `feature/...`.
2. **Colaborador B:** trabaja en otra tarea independiente, por ejemplo, una rama `refactor/...`.
3. **Ambos:** suben sus ramas a GitHub y crean sus respectivos Pull Requests.
4. **Revisión:** revisan mutuamente los cambios.
5. **Integración:** hacen merge de los PR en `main`.
6. **Limpieza:** eliminan las ramas integradas, tanto remotas como locales.
7. **Actualización:** ambos actualizan su `main` local antes de comenzar nuevas tareas.

**Regla fundamental: `main` es siempre el punto de partida y el destino de todas las ramas de desarrollo.**