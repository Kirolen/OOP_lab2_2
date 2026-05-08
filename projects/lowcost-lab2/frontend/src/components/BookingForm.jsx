import { useEffect, useState } from "react";
import { getFlightPricePreview } from "../api/flightApi";
import { createBooking } from "../api/bookingApi";
import { useAuth } from "../context/AuthContext";

export default function BookingForm({ flightId, refreshKey = 0, onBooked }) {
  const { token, isAuthenticated } = useAuth();

  const [baggageCount, setBaggageCount] = useState(0);
  const [hasPriorityBoarding, setHasPriorityBoarding] = useState(false);
  const [preview, setPreview] = useState(null);
  const [previewError, setPreviewError] = useState("");
  const [submitError, setSubmitError] = useState("");
  const [successMessage, setSuccessMessage] = useState("");
  const [isPreviewLoading, setIsPreviewLoading] = useState(false);
  const [isSubmitting, setIsSubmitting] = useState(false);

  useEffect(() => {
    async function loadPreview() {
      try {
        // показуємо loader лише коли preview ще немає взагалі
        if (!preview) {
          setIsPreviewLoading(true);
        }

        setPreviewError("");

        const data = await getFlightPricePreview(flightId, baggageCount, hasPriorityBoarding);
        setPreview(data);
      } catch (error) {
        setPreviewError(error.message);
      } finally {
        setIsPreviewLoading(false);
      }
    }

    loadPreview();
  }, [flightId, baggageCount, hasPriorityBoarding, refreshKey]);

  async function handleSubmit(event) {
    event.preventDefault();

    const authToken = token || localStorage.getItem("lowcost_lab2_token");

    if (!isAuthenticated || !authToken) {
      setSubmitError("Login first to create a booking");
      return;
    }

    try {
      setIsSubmitting(true);
      setSubmitError("");
      setSuccessMessage("");

      const booking = await createBooking(authToken, {
        flightId,
        baggageCount,
        hasPriorityBoarding
      });

      if (onBooked) {
        await onBooked(booking);
      }

      setSuccessMessage(`Booking created: ${booking.bookingReference}`);
    } catch (error) {
      setSubmitError(error.message);
    } finally {
      setIsSubmitting(false);
    }
  }

  return (
    <div className="card">
      <h3>Create booking</h3>

      <form onSubmit={handleSubmit} className="form">
        <label>
          Baggage count
          <input
            type="number"
            min="0"
            value={baggageCount}
            onChange={(e) => setBaggageCount(Number(e.target.value))}
          />
        </label>

        <label className="checkbox">
          <input
            type="checkbox"
            checked={hasPriorityBoarding}
            onChange={(e) => setHasPriorityBoarding(e.target.checked)}
          />
          Priority boarding
        </label>

        {isPreviewLoading && !preview && <p>Calculating price...</p>}

        {preview && (
          <div className="preview-box">
            <p>
              <strong>Ticket:</strong> {Number(preview.currentTicketPrice).toFixed(2)} UAH
            </p>
            <p>
              <strong>Baggage:</strong> {Number(preview.baggagePrice).toFixed(2)} UAH
            </p>
            <p>
              <strong>Priority:</strong> {Number(preview.priorityPrice).toFixed(2)} UAH
            </p>
            <p>
              <strong>Total:</strong> {Number(preview.totalPrice).toFixed(2)} UAH
            </p>
          </div>
        )}

        {previewError && <p className="error">{previewError}</p>}
        {submitError && <p className="error">{submitError}</p>}
        {successMessage && <p className="success">{successMessage}</p>}

        <button className="btn" type="submit" disabled={isSubmitting}>
          {isSubmitting ? "Creating..." : "Book now"}
        </button>
      </form>
    </div>
  );
}