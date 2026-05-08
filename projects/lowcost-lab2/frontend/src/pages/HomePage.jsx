import { Link } from "react-router-dom";

export default function HomePage() {
  return (
    <div className="hero">
      <h1>LowCost Airline</h1>
      <p>
        Search flights, calculate dynamic ticket prices, add baggage and priority boarding,
        create bookings and pay online.
      </p>
      <Link className="btn" to="/flights">
        View flights
      </Link>
    </div>
  );
}