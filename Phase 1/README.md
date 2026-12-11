# Phase 1: Basic Web Interface and Data Input

## Overview
Phase 1 implements an interactive client-side harvest produce registration and validation studio.

## Core Concepts & Implementation
1. **Simple Data-Oriented Use-Case:**
   - Agricultural produce harvest registration & dynamic valuation projection ($Quantity \times Price$).
2. **HTML Pages with Navigation:**
   - Unified responsive navigation (`app-navbar`) linking all marketplace portals and phases.
3. **Multi-Field Form Controls:**
   - Commodity name, agricultural category, variety/grade, harvest quantity, unit (Quintals/Kg/Tonnes), asking price (₹), target APMC mandi, farm location, and farmer email.
   - 1-Click quick fill presets (Sona Masoori Rice, Hybrid Tomato, Alphonso Mango, Nashik Onion).
4. **Real-Time Client-Side JavaScript Validation:**
   - Instant visual checkmarks and error notices on input fields.
   - Non-positive number rejection, email regex verification, and dynamic valuation recalculation.
5. **Dynamic Structured Output:**
   - Client-side table rendering active lots with formatted ₹ currency, status pills, and summary metrics.

## Files
- `phase1-demo.html`: Live interactive data entry and client-side validation studio.

