const BASE_URL = "/api";
const TOKEN_STORAGE_KEY = "wallet_access_token";

export function saveToken(token) {
  localStorage.setItem(TOKEN_STORAGE_KEY, token);
}

export function getToken() {
  return localStorage.getItem(TOKEN_STORAGE_KEY);
}

export function clearToken() {
  localStorage.removeItem(TOKEN_STORAGE_KEY);
}

async function handleResponse(response) {
  if (!response.ok) {
    const body = await response.json().catch(() => ({}));
    throw new Error(body.error || Object.values(body)[0] || `Request failed with status ${response.status}`);
  }
  return response.json();
}

function authHeaders() {
  const token = getToken();
  return token ? { Authorization: `Bearer ${token}` } : {};
}

export async function register(payload) {
  const response = await fetch(`${BASE_URL}/auth/register`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(payload),
  });
  return handleResponse(response);
}

export async function login(payload) {
  const response = await fetch(`${BASE_URL}/auth/login`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(payload),
  });
  return handleResponse(response);
}

export async function getWalletSummary() {
  const response = await fetch(`${BASE_URL}/wallet`, { headers: authHeaders() });
  return handleResponse(response);
}

export async function getTransactionHistory() {
  const response = await fetch(`${BASE_URL}/wallet/transactions`, { headers: authHeaders() });
  return handleResponse(response);
}

export async function postTransaction(payload) {
  const response = await fetch(`${BASE_URL}/wallet/transactions`, {
    method: "POST",
    headers: { "Content-Type": "application/json", ...authHeaders() },
    body: JSON.stringify(payload),
  });
  return handleResponse(response);
}

export async function getAdminUsers() {
  const response = await fetch(`${BASE_URL}/admin/users`, { headers: authHeaders() });
  return handleResponse(response);
}

export async function getHealth() {
  const response = await fetch(`${BASE_URL}/health`);
  return handleResponse(response);
}
