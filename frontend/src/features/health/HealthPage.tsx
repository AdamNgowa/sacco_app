import { useEffect, useState } from "react";
import { ApiError } from "../../shared/api/ApiError";
import { apiRequest } from "../../shared/api/client";

// What Spring Boot Actuator sends back from /actuator/health.
interface HealthResponse {
  status: string;
}

// The page is always in exactly one of these three situations.
type HealthState =
  | { phase: "loading" }
  | { phase: "done"; status: string }
  | { phase: "failed"; message: string; code: string | undefined };

export function HealthPage() {
  const [state, setState] = useState<HealthState>({ phase: "loading" });

  // Runs once, when the page first appears.
  useEffect(() => {
    apiRequest<HealthResponse>("/actuator/health")
      .then((health) => setState({ phase: "done", status: health.status }))
      .catch((error: unknown) => {
        if (error instanceof ApiError) {
          setState({
            phase: "failed",
            message: error.message,
            code: error.code,
          });
        } else {
          setState({
            phase: "failed",
            message: "Unexpected error.",
            code: undefined,
          });
        }
      });
  }, []);

  return (
    <main className="mx-auto max-w-md p-8">
      <h1 className="text-2xl font-bold">SACCO Platform</h1>
      <p className="mt-1 text-sm text-gray-500">Backend connection</p>

      <div className="mt-6 rounded-lg border border-gray-300 p-4" role="status">
        {state.phase === "loading" && <p>Checking the backend…</p>}

        {state.phase === "done" && (
          <p>
            Backend status: <strong>{state.status}</strong>
          </p>
        )}

        {state.phase === "failed" && (
          <>
            <p className="font-medium text-red-600">Cannot reach the backend</p>
            <p className="mt-1 text-sm">{state.message}</p>
            {state.code && (
              <p className="mt-1 text-xs text-gray-500">Code: {state.code}</p>
            )}
          </>
        )}
      </div>
    </main>
  );
}
