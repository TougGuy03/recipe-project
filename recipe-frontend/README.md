# Recipe Book Frontend

A React TypeScript web application for managing recipes with products (ingredients) and dishes. Built with Vite, React Router, Tailwind CSS, and Axios.

## Features

### Product Management
- Create, read, update, and delete products
- Add nutritional information (calories, proteins, fats, carbs per 100g)
- Categorize products (Frozen, Meat, Vegetables, etc.)
- Mark cooking needs (Ready to eat, Semi-finished, Requires cooking)
- Apply dietary flags (Vegan, No Gluten, No Sugar)
- Filter by category, cooking need, and dietary flags
- Search by name
- Sort by various criteria

### Dish Management
- Create, read, update, and delete dishes
- Auto-detect category from dish name using macros (!десерт, !первое, etc.)
- Manage ingredients with quantities
- Auto-calculate nutrition values based on ingredients
- Manual override of calculated nutrition
- Manage dietary flags with availability based on ingredients
- Filter by category and dietary flags
- Search by name

## Getting Started

### Prerequisites
- Node.js 16+
- npm or yarn

### Installation

`ash
npm install
`

### Development

`ash
npm run dev
`

The application will run on http://localhost:5173/

### Build

`ash
npm run build
`

## Project Structure

- **src/components/** - React components
  - **products/** - Product management components
  - **dishes/** - Dish management components
  - **shared/** - Shared UI components
- **src/hooks/** - Custom React hooks for data fetching
- **src/services/** - API communication layer
- **src/types/** - TypeScript type definitions

## API Configuration

Backend API URL: http://localhost:8080/api

## Technologies

- React 18
- TypeScript
- Vite
- React Router
- Axios
- Tailwind CSS

## Notes

### Macro Keywords for Dishes

!десерт, !первое, !второе, !напиток, !салат, !суп, !перекус

### Dietary Flags

Dietary flags for dishes can only be set if all ingredients have the corresponding flag.

