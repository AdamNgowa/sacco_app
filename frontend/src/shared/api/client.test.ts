import { afterEach, describe, expect, it, vi } from "vitest";
import { ApiError } from "./ApiError";
import { apiRequest } from "./client";

function mockFetch(response: Response) {
  const fetchMock = vi.fn().mockResolvedValue(response);
  vi.stubGlobal("fetch", fetchMock);
  return fetchMock;
}

function jsonResponse(body: unknown, status: number) {
  return new Response(JSON.stringify(body), {
    status,
    headers: { "Content-Type": "application/problem+json" },
  });
}

afterEach(() => {
  vi.unstubAllGlobals();
});

describe("apiRequest", () => {
  it("returns the parsed JSON body on success", async () => {
    mockFetch(jsonResponse({ status: "UP" }, 200));

    await expect(
      apiRequest<{ status: string }>("/actuator/health"),
    ).resolves.toEqual({
      status: "UP",
    });
  });

  it("turns a validation problem into an ApiError with field errors", async () => {
    mockFetch(
      jsonResponse(
        {
          title: "Validation failed",
          detail: "One or more fields are invalid.",
          code: "VALIDATION_FAILED",
          fieldErrors: [{ field: "email", message: "must not be blank" }],
        },
        400,
      ),
    );

    const error = await apiRequest("/members", {
      method: "POST",
      body: {},
    }).catch((e: unknown) => e);

    expect(error).toBeInstanceOf(ApiError);
    expect(error).toMatchObject({
      status: 400,
      code: "VALIDATION_FAILED",
      message: "One or more fields are invalid.",
      fieldErrors: [{ field: "email", message: "must not be blank" }],
    });
  });

  it("handles a framework error that has no code", async () => {
    mockFetch(
      jsonResponse(
        {
          title: "Not Found",
          status: 404,
          detail: "No static resource nothing.",
        },
        404,
      ),
    );

    const error = (await apiRequest("/nothing").catch(
      (e: unknown) => e,
    )) as ApiError;

    expect(error.status).toBe(404);
    expect(error.message).toBe("No static resource nothing.");
    expect(error.code).toBeUndefined();
    expect(error.fieldErrors).toEqual([]);
  });

  it("falls back to the status when the error body is not JSON", async () => {
    mockFetch(new Response("<html>Bad gateway</html>", { status: 502 }));

    const error = (await apiRequest("/anything").catch(
      (e: unknown) => e,
    )) as ApiError;

    expect(error.status).toBe(502);
    expect(error.message).toBe("Request failed with status 502");
  });

  it("reports NETWORK_ERROR when no response arrives", async () => {
    vi.stubGlobal(
      "fetch",
      vi.fn().mockRejectedValue(new TypeError("Failed to fetch")),
    );

    const error = (await apiRequest("/anything").catch(
      (e: unknown) => e,
    )) as ApiError;

    expect(error.status).toBe(0);
    expect(error.code).toBe("NETWORK_ERROR");
  });

  it("sends a JSON body with the right header", async () => {
    const fetchMock = mockFetch(jsonResponse({}, 200));

    await apiRequest("/members", { method: "POST", body: { name: "Amina" } });

    const init = fetchMock.mock.calls[0][1] as RequestInit;
    expect(init.method).toBe("POST");
    expect(init.body).toBe('{"name":"Amina"}');
    expect(init.headers).toMatchObject({ "Content-Type": "application/json" });
  });
});
