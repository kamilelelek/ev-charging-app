import { NavLink, Outlet } from 'react-router';

const NAV_ITEMS = [
  { to: '/', label: 'Energy mix', end: true },
  { to: '/charging-window', label: 'Charging window', end: false },
  { to: '/reservations', label: 'Reservations', end: false },
];

export function Layout() {
  return (
    <div className="layout">
      <header className="header">
        <div className="header__inner">
          <span className="header__brand">EV Charging</span>
          <nav className="nav" aria-label="Main">
            {NAV_ITEMS.map((item) => (
              <NavLink
                key={item.to}
                to={item.to}
                end={item.end}
                className={({ isActive }) => (isActive ? 'nav__link nav__link--active' : 'nav__link')}
              >
                {item.label}
              </NavLink>
            ))}
          </nav>
        </div>
      </header>
      <main className="main">
        <Outlet />
      </main>
    </div>
  );
}
