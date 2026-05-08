const API_BASE_URL = import.meta.env.VITE_API_BASE_URL;

async function handleResponse(response) {
  const data = await response.json().catch(() => ({}));

  if (!response.ok) {
    throw new Error(data.message || data.error || "Request failed");
  }

  return data;
}

export async function getFlights(departureAirport = "", arrivalAirport = "") {
  const params = new URLSearchParams();

  if (departureAirport.trim()) {
    params.set("departureAirport", departureAirport.trim());
  }

  if (arrivalAirport.trim()) {
    params.set("arrivalAirport", arrivalAirport.trim());
  }

  const url = params.toString()
    ? `${API_BASE_URL}/flights?${params.toString()}`
    : `${API_BASE_URL}/flights`;

  const response = await fetch(url, {
    cache: "no-store"
  });

  return handleResponse(response);
}

export async function getFlightById(id) {
  const response = await fetch(`${API_BASE_URL}/flights/${id}`, {
    cache: "no-store"
  });

  return handleResponse(response);
}

export async function getFlightPricePreview(id, baggageCount, priority) {
  const params = new URLSearchParams({
    baggageCount: String(baggageCount ?? 0),
    priority: String(Boolean(priority))
  });

  const response = await fetch(`${API_BASE_URL}/flights/${id}/price-preview?${params.toString()}`, {
    cache: "no-store"
  });

  return handleResponse(response);
}