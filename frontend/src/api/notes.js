export async function request(path, method = "GET", data) {
  const response = await fetch("/api" + path, {
    method,
    headers: data ? { "Content-Type": "application/json" } : {},
    body: data ? JSON.stringify(data) : undefined,
  });
  if (!response.ok) {
    if (response.status === 401 && path.startsWith("/notes"))
      window.dispatchEvent(new Event("notes-session-expired"));
    const error = new Error(
      response.status === 404
        ? "This note no longer exists."
        : "Could not complete the request. Please try again.",
    );
    error.status = response.status;
    throw error;
  }
  if (response.status !== 204) return response.json();
}

export const listNotes = () => request("/notes");
export const saveNote = (id, data) =>
  id == null
    ? request("/notes", "POST", data)
    : request("/notes/" + id, "PUT", data);
export const deleteNote = (id) => request("/notes/" + id, "DELETE");
