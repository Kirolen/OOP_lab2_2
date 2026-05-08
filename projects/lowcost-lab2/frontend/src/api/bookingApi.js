const API_BASE_URL = import.meta.env.VITE_API_BASE_URL;

async function handleResponse(response) {
  const data = await response.json().catch(() => ({}));

  if (!response.ok) {
    throw new Error(data.message || data.error || "Request failed");
  }

  return data;
}

export async function createBooking(token, payload) {
  const response = await fetch(`${API_BASE_URL}/bookings`, {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
      Authorization: `Bearer ${token}`
    },
    body: JSON.stringify(payload)
  });

  return handleResponse(response);
}

export async function getMyBookings(token) {
  const response = await fetch(`${API_BASE_URL}/bookings/my`, {
    headers: {
      Authorization: `Bearer ${token}`
    }
  });

  return handleResponse(response);
}

export async function getBookingById(token, bookingId) {
  const response = await fetch(`${API_BASE_URL}/bookings/${bookingId}`, {
    headers: {
      Authorization: `Bearer ${token}`
    }
  });

  return handleResponse(response);
}

export async function payBooking(token, bookingId, paymentMethod = "CARD") {
  const response = await fetch(
    `${API_BASE_URL}/bookings/${bookingId}/pay?paymentMethod=${encodeURIComponent(paymentMethod)}`,
    {
      method: "POST",
      headers: {
        Authorization: `Bearer ${token}`
      }
    }
  );

  return handleResponse(response);
}