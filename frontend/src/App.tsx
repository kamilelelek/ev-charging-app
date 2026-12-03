import { Navigate, Route, Routes } from 'react-router';
import { Layout } from './components/Layout';
import { ChargingWindowPage } from './pages/ChargingWindowPage';
import { EnergyMixPage } from './pages/EnergyMixPage';
import { ReservationsPage } from './pages/ReservationsPage';

function App() {
  return (
    <Routes>
      <Route element={<Layout />}>
        <Route index element={<EnergyMixPage />} />
        <Route path="charging-window" element={<ChargingWindowPage />} />
        <Route path="reservations" element={<ReservationsPage />} />
        <Route path="*" element={<Navigate to="/" replace />} />
      </Route>
    </Routes>
  );
}

export default App;
