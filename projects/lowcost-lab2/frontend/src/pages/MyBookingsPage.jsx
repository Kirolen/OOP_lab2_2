import { useEffect, useState } from "react";
import { getMyBookings, payBooking } from "../api/bookingApi";
import { useAuth } from "../context/AuthContext";

export default function MyBookingsPage() {
  const { token } = useAuth();

  const [bookings, setBookings] = useState([]);
  const [error, setError] = useState("");
  const [actionMessage, setActionMessage] = useState("");
  const [isLoading, setIsLoading] = useState(true);

  async function loadBookings() {
    const authToken = token || localStorage.getItem("lowcost_lab2_token");

    if (!authToken) {
      setError("You are not authenticated");
      setIsLoading(false);
      return;
    }

    try {
      setIsLoading(true);
      setError("");
      const data = await getMyBookings(authToken);
      setBookings(data);
    } catch (err) {
      setError(err.message);
    } finally {
      setIsLoading(false);
    }
  }

  useEffect(() => {
    loadBookings();
  }, []);

  async function handlePay(bookingId) {
    const authToken = token || localStorage.getItem("lowcost_lab2_token");

    if (!authToken) {
      setError("You are not authenticated");
      return;
    }

    try {
      setActionMessage("");
      setError("");
      await payBooking(authToken, bookingId, "CARD");
      setActionMessage(`Booking #${bookingId} paid successfully`);
      await loadBookings();
    } catch (err) {
      setError(err.message);
    }
  }

  return (
    <div>
      <h1>My bookings</h1>

      {isLoading && <p>Loading bookings...</p>}
      {error && <p className="error">{error}</p>}
      {actionMessage && <p className="success">{actionMessage}</p>}

      {!isLoading && !error && bookings.length === 0 && (
        <p>You have no bookings yet.</p>
      )}

      <div className="grid">
        {bookings.map((booking) => (
          <div className="card" key={booking.id}>
            <h3>{booking.bookingReference}</h3>
            <p>
              <strong>Flight ID:</strong> {booking.flightId}
            </p>
            <p>
              <strong>Baggage:</strong> {booking.baggageCount}
            </p>
            <p>
              <strong>Priority:</strong> {booking.hasPriorityBoarding ? "Yes" : "No"}
            </p>
            <p>
              <strong>Total:</strong> {Number(booking.totalPrice).toFixed(2)} UAH
            </p>
            <p>
              <strong>Status:</strong> {booking.status}
            </p>

            {booking.status !== "PAID" && (
              <button className="btn" onClick={() => handlePay(booking.id)}>
                Pay now
              </button>
            )}
          </div>
        ))}
      </div>
    </div>
  );
}