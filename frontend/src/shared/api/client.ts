import { ApiError } from "./ApiError";
import type { FieldViolation } from "./ApiError";

const baseUrl: string = import.meta.env.VITE_API_BASE_URL ?? "";

interface ProblemBody {
  title?: string;
  detail?: string;
  code?: string;
  fieldErrors?: FieldViolation[];
}

interface RequestOptions {
  method?: string;
  body?: unknown;
}

// The single place that talks to the backend. Paths start with "/".
export async function apiRequest<T>(
  path: string,
  options: RequestOptions = {},
): Promise<T> {
  const hasBody = options.body !== undefined;

  let response: Response;
  try {
    response = await fetch(`${baseUrl}${path}`, {
      method: options.method ?? "GET",
      headers: {
        // The backend sends errors as application/problem+json.
        Accept: "application/json, application/problem+json",
        ...(hasBody ? { "Content-Type": "application/json" } : {}),
      },
      body: hasBody ? JSON.stringify(options.body) : undefined,
    });
  } catch {
    throw new ApiError(
      0,
      "Cannot reach the server. Check your connection and try again.",
      "NETWORK_ERROR",
    );
  }

  if (!response.ok) {
    throw await toApiError(response);
  }
  if (response.status === 204) {
    return undefined as T;
  }
  return (await response.json()) as T;
}

async function toApiError(response: Response): Promise<ApiError> {
  let body: ProblemBody = {};
  try {
    body = (await response.json()) as ProblemBody;
  } catch {
    // The body was not JSON (for example an error page from a proxy).
    // We fall back to the status line below.
  }
  return new ApiError(
    response.status,
    body.detail ??
      body.title ??
      `Request failed with status ${response.status}`,
    body.code,
    body.fieldErrors ?? [],
  );
}
