# Correcciones de historial y mensajes de commit

Este documento deja constancia de los commits cuyo **mensaje o formato no cumple** las reglas de la práctica, así como de los **merges** que rompieron la linealidad del historial.  
Para cada caso indicamos el mensaje actual y el que **debería** haberse usado conforme al formato:

---

## 1) Commits con mensaje incorrecto

| Mensaje actual | Mensaje correcto | Notas |
|---|---|---|
| git commit -m "[VARIOS] Implementadas funcionalidades 1-6: validación de creación de encuestas, búsqueda con recuento de respuestas, obtención por ID con estadísticas, registro/actualización de respuestas, cancelación y obtención filtrada de respuestas" | **[VARIOS]** Implementadas funcionalidades 1–6: validación de creación de encuestas, búsqueda con recuento, obtención por ID con estadísticas, registro/actualización de respuestas, cancelación y obtención filtrada. | No debe incluir `git commit -m` en el mensaje. |
| **[VARIOS]** Implementadas funcionalidades 1 y 3 con validaciones, conteos y pruebas. | **[FUNC-1]** Validaciones y creación de encuesta (servicio/DAO) + pruebas. **Y** **[FUNC-3]** Obtener encuesta por id con recuentos + pruebas. | Deberían subirse como **dos commits separados**, uno por funcionalidad, en lugar de un solo commit con etiqueta **[VARIOS]**. |
| **[VARIOS]** Añadidos tests de funcionalidades 2 y 4: búsqueda de encuestas con contadores y registro/actualización de respuestas. | **[FUNC-2]** Añadidas pruebas de búsqueda de encuestas con contadores (findSurveys). **Y** **[FUNC-4]** Añadidas pruebas de registro y actualización de respuestas (answerSurvey). | Deberían subirse como **dos commits separados**, uno por funcionalidad, en lugar de un solo commit con etiqueta **[VARIOS]**. |
| **[VARIOS]** Añadidos tests adicionales de funcionalidades 2 y 4: búsqueda con keyword vacía, error por encuesta inexistente y actualización del timestamp en respuestas. | **[FUNC-2]** Añadido test de búsqueda con palabra clave vacía. **Y** **[FUNC-4]** Añadidos tests de error por encuesta inexistente y actualización del timestamp. | Deberían subirse como **dos commits separados**, uno por funcionalidad, en lugar de un solo commit con etiqueta **[VARIOS]**. |
| **[VARIOS]** Añadidos tests de funcionalidades 5 y 6: cancelación de encuestas mediante servicio y obtención de respuestas tras cancelación. | **[FUNC-5]** Añadido test para cancelar encuestas mediante servicio. **Y** **[FUNC-6]** Añadido test para obtener respuestas tras cancelación. | Deberían subirse como **dos commits separados**, uno por funcionalidad, en lugar de un solo commit con etiqueta **[VARIOS]**. |

---

## 2) Merges que rompen la linealidad

Se registraron varios merges desde `origin/master` que introdujeron commits de fusión y conflictos:

- `Merge remote-tracking branch 'origin/master'`
- `Merge remote-tracking branch 'origin/master'`
  - **Conflicts:** `ws-app-model/src/main/java/es/udc/ws/app/model/appservice/AppServiceImpl.java`

**Qué debería haberse hecho**: realizar un **rebase antes de subir** para mantener el historial **lineal**.  
**Acción preventiva**: estos merges podían haberse evitado con `git pull --rebase` o mediante la opción **Update Project** del IDE *IntelliJ IDEA*.