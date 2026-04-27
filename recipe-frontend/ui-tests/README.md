# UI System Tests Package

This package contains end-to-end system tests for the frontend UI using Playwright.

## Scope

Tests cover the system behavior through the browser (real UI + real backend API), without API mocks.

## Test Design Techniques

### Equivalence Partitioning

Covered classes:

1. Product macros sum:
- Valid class: `proteins + fats + carbs <= 100`
- Invalid class: `proteins + fats + carbs > 100`

2. Dish creation prerequisites:
- Valid class: dish has at least one ingredient
- Invalid class: dish has no ingredients

3. Dish category source:
- Valid class: category derived from macro in dish name

### Boundary Value Analysis

Covered boundaries:

1. Product name length lower boundary around `minLength = 2`:
- `1` character (invalid)
- `2` characters (valid)

2. Product photos max boundary:
- `5` photos allowed
- UI blocks adding the 6th photo

3. Dish macros sum boundary around `portionSize`:
- exact boundary: `sum == portionSize` (valid)
- just above boundary: `sum = portionSize + 0.1` (invalid)

## Structure

- `tests/products.system.spec.ts` - product form UI system tests
- `tests/dishes.system.spec.ts` - dish form UI system tests
- `tests/helpers/api.ts` - API helpers for test isolation (`cleanDatabase`) and seed data

## Prerequisites

1. Backend is running at `http://localhost:8080`
2. Frontend dependencies are installed in `../`
3. This package dependencies are installed

## Installation

```bash
cd recipe-frontend/ui-tests
npm install
npm run install:browsers
```

## Run

```bash
npm test
```

Optional environment variables:

- `UI_BASE_URL` (default: `http://127.0.0.1:4173`)
- `API_BASE_URL` (default: `http://localhost:8080/api`)

## Notes for Submission

When submitting the lab, provide:

1. Repository URL
2. Branch name
3. Direct link to this package folder and test files
