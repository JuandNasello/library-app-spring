---
name: git-commit-skill
description: 'Usa esta skill cuando el usuario quiera crear un commit de Git o dividir los cambios en más de un commit. También úsala si invoca "/git-commit-skill" o pide un commit convencional. La skill examina las diferencias, prepara los archivos relacionados, redacta un mensaje de Conventional Commits y ejecuta git commit. No la uses si el usuario solo quiere un mensaje de commit, sin crear el commit. No la uses para hacer push, abrir un pull request, rebase ni modificar el historial de commits.'
license: MIT
compatibility: 'Requiere Git. La opción `--resolved` de `git add` requiere Git 2.56 o posterior. Las versiones anteriores usan la alternativa del paso 3.'
allowed-tools: shell(git:*)
---

# Crear commits con Conventional Commits

Crea commits de Git que sigan la especificación [Conventional Commits 1.0.0](https://www.conventionalcommits.org/en/v1.0.0/). Determina el tipo, el ámbito y el resumen a partir de las diferencias.

## Formato del mensaje

```text
<tipo>(<ámbito>): <resumen>

<cuerpo>

<pie>
```

- El ámbito, el cuerpo y el pie son opcionales. Si no hay ámbito, escribe `<tipo>: <resumen>`.
- Usa el infinitivo como convención para el resumen: "agregar", no "agregado" ni "agrega". Conventional Commits no exige un modo verbal específico.
- Mantén la primera línea en 72 caracteres o menos. No pongas un punto al final.
- En el cuerpo, explica qué cambió y por qué.
- Escribe cada pie como `Token: valor` o `Token #valor`, por ejemplo `Refs: #456` o `Closes #123`. Conventional Commits acepta ambas formas, pero Git solo interpreta `Token: valor` como un trailer. En los tokens, reemplaza los espacios por guiones.

## Tipos

Conventional Commits define el significado de `feat` y `fix`, pero permite otros tipos. La lista siguiente recoge tipos habituales de la convención de Angular ([`@commitlint/config-conventional`](https://github.com/conventional-changelog/commitlint/tree/master/%40commitlint/config-conventional)). Si el repositorio tiene su propia lista, usa esa lista.

| Tipo       | Se usa para                                      |
| ---------- | ----------------------------------------------- |
| `feat`     | Una funcionalidad nueva                          |
| `fix`      | Una corrección de errores                        |
| `docs`     | Solo documentación                               |
| `style`    | Cambios de formato sin modificar la lógica       |
| `refactor` | Un cambio de código que no sea una funcionalidad ni una corrección |
| `perf`     | Una mejora de rendimiento                        |
| `test`     | Tests nuevos o modificados                       |
| `build`    | El sistema de compilación o las dependencias     |
| `ci`       | La configuración de CI                           |
| `chore`    | Otras tareas de mantenimiento                    |
| `revert`   | Revertir un commit anterior                      |

## Cambios incompatibles

Pon `!` antes de los dos puntos o agrega un pie `BREAKING CHANGE:`. Escribe el token en mayúsculas. `BREAKING-CHANGE:` también es válido.

```text
feat(api)!: eliminar los endpoints v1

BREAKING CHANGE: Los clientes deben usar los endpoints v2.
```

## Flujo de trabajo

### 1. Lee las reglas del repositorio

Antes de redactar el mensaje, busca las reglas para los commits:

- Una configuración de commitlint, por ejemplo `commitlint.config.js` o `.commitlintrc.json`.
- `CONTRIBUTING.md`.
- Los mensajes recientes: `git log --oneline -10`.

Si una regla del repositorio difiere de esta skill, sigue la regla del repositorio.

### 2. Examina los cambios

```bash
git status --porcelain
git diff --staged
git diff
```

Si no hay cambios, ejecuta las comprobaciones del inicio del paso 3. Si detectan `MERGE_HEAD`, continúa. Si no, informa al usuario lo que muestra `git status --long`. No crees un commit vacío.

### 3. Prepara los archivos

Primero, comprueba si hay una operación en curso. Ejecuta cada comando por separado; no los encadenes con `&&`. Si estás en un subdirectorio, ejecuta cada comando de este paso como `git -C <raíz> ...`. `git rev-parse --show-toplevel` muestra la raíz.

```bash
git rev-parse -q --verify --symbolic-full-name MERGE_HEAD
git rev-parse -q --verify --symbolic-full-name CHERRY_PICK_HEAD
git rev-parse -q --verify --symbolic-full-name REVERT_HEAD
git diff --name-only --diff-filter=U --no-relative
git status --long
```

Si hay una operación en curso, `rev-parse` muestra el nombre de una referencia. Si no, no muestra nada y termina con código de salida 1. El comando `git diff` lista los archivos sin resolver. También detecta conflictos que no tienen una referencia, como los que puede dejar `git stash pop`. `git status --long` muestra los demás casos.

**Si hay una operación en curso o archivos sin resolver**, no quites archivos del área de preparación ni dividas el commit. El índice contiene el resultado de la operación. Si quitas un archivo del área de preparación, Git puede descartar los cambios de la otra parte o eliminar una entrada de conflicto.

- Detente e informa al usuario si `git status --long` muestra "rebase in progress", "You are in the middle of an am session", "Cherry-pick currently in progress" o "Revert currently in progress".
- Ejecuta `git status --porcelain=v2`. Las líneas que empiezan con `u` indican archivos sin resolver. Solo puedes resolver un archivo si se cumplen todas estas condiciones:
  - La línea empieza con `u UU N...` o `u AA N...`.
  - Cada modo de la línea es `100644`, `100755` o `000000`.
  - Para ese archivo, `git diff --no-relative` no muestra `Binary files differ`.
- Pregunta al usuario cómo resolver los demás archivos sin resolver. Git no puede detectar marcadores de conflicto en estos archivos. `git add --resolved` y las comprobaciones siguientes pueden prepararlos sin advertencias. Prepara cada archivo de este tipo solo después de que el usuario lo haya resuelto: `git add -- <ruta>`.
- Con Git 2.56 o posterior, prepara los archivos que puedas resolver con `git add --resolved -- <rutas>`.
- En versiones anteriores de Git, comprueba esos archivos y prepáralos:

```bash
git diff --check -- path/to/file1 path/to/file2
git add -- path/to/file1 path/to/file2
```

- Prepara los archivos solo si `git diff --check` no encuentra líneas con "leftover conflict marker". Ignora las advertencias de espacios en blanco que provengan de la otra rama.
- Luego, con cualquier versión de Git, ejecuta `git diff --name-only --no-relative` y `git ls-files --others --exclude-standard`. Estos comandos listan los cambios en otros archivos. Omite los archivos que sigan sin resolver.
- Muéstrale esas rutas al usuario y pregunta si pertenecen al commit. Prepara solo las rutas aprobadas con `git add -- <rutas>`.
- Git pone entre comillas algunas rutas; por ejemplo, las que contienen caracteres no ASCII. `git add` falla con una ruta entrecomillada. Pregúntale al usuario qué hacer con esos archivos.

**Si no hay una operación en curso ni archivos sin resolver**, incluye un solo cambio lógico en cada commit. Si los archivos preparados contienen más de un cambio, primero quita del área de preparación los archivos de los otros cambios. Después, prepara los archivos de este cambio:

- Antes de ejecutar `git add` para una ruta que ya tiene cambios preparados, compara `git diff --staged -- <ruta>` y `git diff -- <ruta>`. Si ambos muestran cambios, no vuelvas a preparar la ruta completa: incluiría también los cambios no preparados. Conserva el staging existente y pregunta al usuario si quiere incluir esos cambios. Solo si los aprueba, ejecuta `git add -- <ruta>`; si no, conserva el staging y excluye esa ruta de los comandos `git add` posteriores.

```bash
git reset -q -- path/to/other-file1 path/to/other-file2
git add -- path/to/file1 path/to/file2
git add -- '*.test.*'
git add -- src/components/
```

- Pon los patrones glob entre comillas. Sin comillas, el shell expande el patrón y no encuentra los archivos en subdirectorios.
- No uses `git add -p` ni `git add -i`. Estos comandos esperan que una persona ingrese datos.
- Revisa la lista de archivos preparados con `git diff --staged --name-only`. No incluyas secretos en el commit, como archivos `.env`, `credentials.json` o claves privadas.

### 4. Redacta el mensaje

Determina cada parte a partir de las diferencias:

- **Tipo**: la clase de cambio.
- **Ámbito**: el módulo o área afectada.
- **Resumen**: qué cambió, en una línea.

### 5. Crea el commit

Si en el paso 3 detectaste `MERGE_HEAD`, ejecuta `git commit --no-edit` sin rutas y sin la opción `--cleanup`. Así se conserva el mensaje que preparó Git. No escribas un mensaje nuevo con `-m`. El mensaje puede conservar las líneas de comentario `Conflicts:` de Git; no las elimines. Si detectaste `CHERRY_PICK_HEAD` o `REVERT_HEAD`, detente e informa al usuario como indica el paso 3; no ejecutes `git commit` desde esta skill.

En los demás casos:

Usa una opción `-m` distinta para cada párrafo. Git los separa con una línea en blanco. Este comando funciona en Bash, PowerShell y otros shells.

```bash
git commit -m "feat(auth): agregar renovación de tokens"
git commit -m "fix(parser): aceptar entrada vacía" -m "Un archivo vacío provocaba un error." -m "Closes: #123"
```

Para un mensaje largo, escríbelo en un archivo temporal y luego ejecuta `git commit -F <archivo>`.

### 6. Comprueba que el commit sea correcto

```bash
git log -1 --stat --first-parent
git status --porcelain
```

## Reglas de seguridad

- No cambies la configuración de Git.
- No uses `--no-verify` a menos que el usuario lo pida. Los hooks pueden estar en `.git/hooks` o en la configuración de Git.
- Si falla un hook, Git no crea el commit. Corrige el problema, vuelve a preparar los archivos y ejecuta el mismo comando `git commit`. No uses `--amend`, porque modifica el commit anterior.
- No modifiques el historial de commits a menos que el usuario lo pida. No uses `git reset --hard`, `git rebase` ni el comando experimental `git history`.
- No hagas push a menos que el usuario lo pida. No hagas force push a la rama predeterminada.
