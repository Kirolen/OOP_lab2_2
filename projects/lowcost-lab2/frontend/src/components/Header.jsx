import { Link, NavLink } from "react-router-dom";
import { useAuth } from "../context/AuthContext";

export default function Header() {
  const { user, isAuthenticated, logout } = useAuth();

  return (
    <header className="header">
      <div className="container header-inner">
        <Link to="/" className="logo">
          LowCost Airline
        </Link>

        <nav className="nav">
          <NavLink to="/flights">Flights</NavLink>
          {isAuthenticated && <NavLink to="/my-bookings">My bookings</NavLink>}
        </nav>

        <div className="auth-box">
          {isAuthenticated ? (
            <>
              <span className="user-badge">
                {user?.fullName || user?.email} ({user?.role})
              </span>
              <button className="btn btn-secondary" onClick={logout}>
                Logout
              </button>
            </>
          ) : (
            <>
              <Link className="btn btn-secondary" to="/login">
                Login
              </Link>
              <Link className="btn" to="/register">
                Register
              </Link>
            </>
          )}
        </div>
      </div>
    </header>
  );
}