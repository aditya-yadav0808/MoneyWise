# MoneyWise – Money Manager (React frontend)

Responsive fintech dashboard with a **User panel** and an **Admin panel**.
Built with React 18 + Vite, React Router 6, Tailwind CSS 3, Recharts, React Hook Form, Axios and Lucide icons.
Data is stored by the Spring Boot + DynamoDB backend. See ../../README.md.

## Run

```bash
npm install
npm run dev        # http://localhost:5173
npm run build      # production build
```

## Demo accounts

| Role  | Email            | Password   |
|-------|------------------|------------|
| User  | user@demo.com    | User@123   |
| Admin | admin@demo.com   | Admin@123  |

The login page also has one-click **Demo user** / **Demo admin** buttons.
Demo accounts exist only when the backend runs with SEED_DEMO=true.

