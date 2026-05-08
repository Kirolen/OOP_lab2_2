import { Link } from "react-router-dom";

export default function FlightCard({ flight }) {
  return (
    <div className="card">
      <h3>
        {flight.flightNumber}: {flight.departureAirport} → {flight.arrivalAirport}
      </h3>

      <p>
        <strong>Departure:</strong> {new Date(flight.departureTime).toLocaleString()}
      </p>
      <p>
        <strong>Arrival:</strong> {new Date(flight.arrivalTime).toLocaleString()}
      </p>
      <p>
        <strong>Seats left:</strong> {flight.availableSeats} / {flight.totalSeats}
      </p>
      <p>
        <strong>Current price:</strong> {Number(flight.currentPrice).toFixed(2)} UAH
      </p>

      <Link className="btn" to={`/flights/${flight.id}`}>
        View details
      </Link>
    </div>
  );
}