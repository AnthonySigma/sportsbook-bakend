# Endpoints administrativos

## Eventos

| Método | Endpoint | Función |
|---|---|---|
| GET | `/api/admin/eventos` | Listar eventos |
| GET | `/api/admin/eventos/{id}` | Obtener evento |
| POST | `/api/admin/eventos` | Crear evento |
| PUT | `/api/admin/eventos/{id}` | Editar evento |
| PUT | `/api/admin/eventos/{id}/suspender` | Suspender |
| PUT | `/api/admin/eventos/{id}/reactivar` | Reactivar |

## Mercados

| Método | Endpoint | Función |
|---|---|---|
| GET | `/api/admin/mercados/evento/{eventoId}` | Listar por evento |
| GET | `/api/admin/mercados/{id}` | Obtener mercado |
| POST | `/api/admin/mercados` | Crear mercado |
| PUT | `/api/admin/mercados/{id}` | Editar mercado |
| PUT | `/api/admin/mercados/{id}/suspender` | Suspender |
| PUT | `/api/admin/mercados/{id}/reactivar` | Reactivar |

## Selecciones

| Método | Endpoint | Función |
|---|---|---|
| GET | `/api/admin/selecciones/mercado/{mercadoId}` | Listar por mercado |
| GET | `/api/admin/selecciones/{id}` | Obtener selección |
| PUT | `/api/admin/selecciones/{id}` | Editar nombre y momio |
| PUT | `/api/admin/selecciones/{id}/momio` | Cambiar solo momio |
| PUT | `/api/admin/selecciones/{id}/suspender` | Suspender |
| PUT | `/api/admin/selecciones/{id}/reactivar` | Reactivar |
