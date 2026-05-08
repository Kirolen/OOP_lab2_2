import { useEffect, useState } from "react";
import { useParams } from "react-router-dom";
import { getFlightById } from "../api/flightApi";
import BookingForm from "../components/BookingForm";

export default function FlightDetailsPage() {
  const { id } = useParams();

  const [flight, setFlight] = useState(null);
  const [error, setError] = useState("");
  const [isLoading, setIsLoading] = useState(true);
  const [refreshKey, setRefreshKey] = useState(0);

  async function loadFlight(showLoader = true) {
    try {
      if (showLoader) {
        setIsLoading(true);
      }

      const data = await getFlightById(id);
      setFlight(data);
      setError("");
    } catch (err) {
      setError(err.message);
    } finally {
      if (showLoader) {
        setIsLoading(false);
      }
    }
  }

  useEffect(() => {
    loadFlight(true);
  }, [id]);

  async function handleBooked() {
    await loadFlight(false);
    setRefreshKey((prev) => prev + 1);
  }

  if (isLoading) {
    return <p>Loading flight...</p>;
  }

  if (error) {
    return <p className="error">{error}</p>;
  }

  if (!flight) {
    return <p>Flight not found</p>;
  }

  return (
    <div className="details-layout">
      <div className="card">
        <h1>
          {flight.flightNumber}: {flight.departureAirport} → {flight.arrivalAirport}
        </h1>

        <p>
          <strong>Departure:</strong> {new Date(flight.departureTime).toLocaleString()}
        </p>
        <p>
          <strong>Arrival:</strong> {new Date(flight.arrivalTime).toLocaleString()}
        </p>
        <p>
          <strong>Base price:</strong> {Number(flight.basePrice).toFixed(2)} UAH
        </p>
        <p>
          <strong>Current price:</strong> {Number(flight.currentPrice).toFixed(2)} UAH
        </p>
        <p>
          <strong>Seats left:</strong> {flight.availableSeats} / {flight.totalSeats}
        </p>
        <p>
          <strong>Status:</strong> {flight.status}
        </p>
      </div>

      <BookingForm
        flightId={Number(id)}
        refreshKey={refreshKey}
        onBooked={handleBooked}
      />
    </div>
  );
}