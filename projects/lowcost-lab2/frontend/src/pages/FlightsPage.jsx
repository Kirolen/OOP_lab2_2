import { useEffect, useState } from "react";
import { getFlights } from "../api/flightApi";
import FlightCard from "../components/FlightCard";

export default function FlightsPage() {
  const [flights, setFlights] = useState([]);
  const [departureAirport, setDepartureAirport] = useState("");
  const [arrivalAirport, setArrivalAirport] = useState("");
  const [error, setError] = useState("");
  const [isLoading, setIsLoading] = useState(true);

  async function loadFlights(dep = departureAirport, arr = arrivalAirport) {
    try {
      setIsLoading(true);
      setError("");
      const data = await getFlights(dep, arr);
      setFlights(data);
    } catch (err) {
      setError(err.message);
    } finally {
      setIsLoading(false);
    }
  }

  useEffect(() => {
    loadFlights("", "");
  }, []);

  function handleSubmit(event) {
    event.preventDefault();
    loadFlights(departureAirport, arrivalAirport);
  }

  function handleReset() {
    setDepartureAirport("");
    setArrivalAirport("");
    loadFlights("", "");
  }

  return (
    <div>
      <h1>Flights</h1>

      <div className="card">
        <form onSubmit={handleSubmit} className="form">
          <label>
            Departure airport
            <input
              value={departureAirport}
              onChange={(e) => setDepartureAirport(e.target.value)}
              placeholder="Kyiv"
            />
          </label>

          <label>
            Arrival airport
            <input
              value={arrivalAirport}
              onChange={(e) => setArrivalAirport(e.target.value)}
              placeholder="Berlin"
            />
          </label>

          <div style={{ display: "flex", gap: "10px", flexWrap: "wrap" }}>
            <button className="btn" type="submit">
              Search
            </button>
            <button className="btn btn-secondary" type="button" onClick={handleReset}>
              Reset
            </button>
          </div>
        </form>
      </div>

      {isLoading && <p>Loading flights...</p>}
      {error && <p className="error">{error}</p>}

      {!isLoading && !error && flights.length === 0 && (
        <p>No flights found for your filters.</p>
      )}

      <div className="grid">
        {flights.map((flight) => (
          <FlightCard key={flight.id} flight={flight} />
        ))}
      </div>
    </div>
  );
}