// One problem with one field. Matches FieldViolaiton in GlobalExceptionHandler.
export interface FieldViolation {
  field: string;
  message: string;
}

// What every failed backend call turns into. It mirrors the backend's
// ProblemDetail: a status, an optional machine-readable code and field errors.
export class ApiError extends Error {
  readonly status: number;
  readonly code: string | undefined;
  readonly fieldErrors: FieldViolation[];

  constructor(
    status: number,
    message: string,
    code?: string,
    fieldErrors: FieldViolation[] = [],
  ) {
    super(message);
    this.name = "ApiError";
    this.status = status;
    this.code = code;
    this.fieldErrors = fieldErrors;
  }
}
