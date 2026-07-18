# Reglas de negocio

## Eventos

- Un evento suspendido no acepta nuevas apuestas.
- Un evento finalizado no debe permitir cambios administrativos normales.

## Mercados

- Un mercado suspendido no acepta apuestas.
- Editar un mercado no elimina ni recrea sus selecciones.
- Las selecciones conservan sus identificadores.

## Selecciones

- El campo `estado` representa el resultado deportivo.
- El campo `activa` representa si acepta apuestas.
- El momio mínimo permitido es 1.01.
- Cada cambio de momio debe registrarse en `historial_momios`.

## Apuestas

- No se pueden agregar dos selecciones del mismo mercado.
- El momio se congela al momento de confirmar la apuesta.
- Una apuesta histórica no cambia aunque el momio actual se modifique.
