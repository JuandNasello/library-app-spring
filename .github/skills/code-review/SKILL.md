---
name: code-review-skill
description: Revisa cambios de código en profundidad y presenta hallazgos organizados por severidad. Actívala con /code-review-skill.
license: Apache-2.0
metadata:
  author: workspace-owner
  version: "1.0.0"
  category: development
  tags: "code-review, correctness, security, quality"
---

# Code Review

Realiza una revisión de código antes de confirmar o integrar cambios, para analizar archivos concretos, obtener una segunda opinión o auditar posibles problemas de seguridad. Responde siempre en español.

## Flujo de revisión

1. **Delimita los cambios.** Identifica el alcance solicitado. Puede ser:
   - Cambios preparados: `git diff --staged`.
   - Cambios locales: `git diff`.
   - Un archivo o conjunto de archivos especificado por el usuario.
   - Comparación de ramas: `git diff base...rama`.
   - Si no se especifica el alcance, revisa los cambios locales disponibles. No asumas una rama base; si hace falta y no puede deducirse, pregunta cuál usar.
   - Si no hay cambios locales y el usuario no indicó archivos ni ramas, informa que no hay cambios disponibles para revisar y pregunta qué alcance quiere revisar. No amplíes la revisión a todo el repositorio por defecto.
2. **Comprende el contexto.** Lee los archivos afectados y el código relacionado necesario para verificar el comportamiento, incluidos los tests relevantes. No limites el análisis a las líneas modificadas cuando el contexto circundante pueda cambiar su significado.
3. **Analiza los cambios.** Busca problemas concretos en:
   - **Corrección:** errores lógicos, resultados incorrectos, fallos y casos límite.
   - **Seguridad:** validación de entradas, exposición de secretos y vulnerabilidades como inyección o XSS.
   - **Rendimiento:** trabajo repetido, escalabilidad y uso o liberación de recursos.
   - **Legibilidad:** claridad, nombres y consistencia con los patrones existentes.
   - **Tests:** cobertura del comportamiento nuevo o modificado y de sus casos límite.
4. **Clasifica y reporta.** Ordena los hallazgos por severidad. Incluye solo problemas sustentados por el código y explica su impacto; evita especulaciones, preferencias de estilo y duplicados. No cambies el código salvo que el usuario también solicite una corrección.

## Severidades

- **Crítico:** defecto que debe corregirse antes de integrar, como un fallo grave de funcionalidad, una vulnerabilidad explotable o pérdida/corrupción de datos.
- **Advertencia:** problema importante que probablemente cause errores, riesgo de seguridad, degradación o mantenimiento costoso, pero que no alcanza el nivel crítico.
- **Sugerencia:** mejora no bloqueante que aporta claridad, robustez o cobertura de tests.

## Formato de respuesta

### Hallazgos

Para cada hallazgo, usa este formato:

**[Crítico | Advertencia | Sugerencia] Título breve**  
`ruta/al/archivo:línea`  
Explica qué falla, en qué condiciones y cuál sería su impacto. Si es útil, indica una corrección concreta.

Presenta primero los hallazgos críticos, luego las advertencias y por último las sugerencias. Cita ubicaciones precisas y, cuando sea posible, ancla el hallazgo en las líneas modificadas. No reportes como defecto algo que no puedas justificar con evidencia.

Si no encuentras problemas, indícalo explícitamente. Añade al final una nota breve sobre los tests ejecutados o sobre los que no se ejecutaron; no afirmes haberlos ejecutado si no fue así.
