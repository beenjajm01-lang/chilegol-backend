## Guía de Ejecución Rápida

### Opción A: Levantar desde GitHub con Docker (Estándar)

1. **Clonar ambos repositorios:**
   ```bash
   git clone [https://github.com/beenjajm01-lang/chilegol-backend.git](https://github.com/beenjajm01-lang/chilegol-backend.git)
   git clone -b ev3-frontend [https://github.com/vsaezm/chilegol-store-frontend.git](https://github.com/vsaezm/chilegol-store-frontend.git)

   Entra a chilegol-backend, coloca tu archivo .env en la raíz y ejecuta:

   cd chilegol-backend
docker compose up --build

Levantar el Frontend (en otra terminal):

cd chilegol-store-frontend
npm install
npm run dev

