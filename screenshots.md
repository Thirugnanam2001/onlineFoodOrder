# System Screenshots & UI Mockups - Online Food Order System

This document hosts mockups demonstrating the interfaces and process workflow designs.

---

## 1. React Order Form Interface
The React Order Form provides a text entry layout for placing new food orders, including input fields for Customer Name, Food Item, and Amount, along with inline validation errors:

![FeastFlow React Order Form](file:///C:/Users/mrwis/.gemini/antigravity-ide/brain/47152e3f-781b-4226-a7cb-e3fceda2a001/order_form_mockup_1781286651144.png)

---

## 2. React Live Order Dashboard
The React Dashboard displays live order statistics and a responsive grid layout of orders. It polls every 2 seconds via Axios to retrieve real-time status updates:

![FeastFlow React Live Dashboard](file:///C:/Users/mrwis/.gemini/antigravity-ide/brain/47152e3f-781b-4226-a7cb-e3fceda2a001/order_dashboard_mockup_1781286667737.png)

---

## 3. Camunda BPMN Orchestration Workflow
The BPMN process definition running within the embedded Camunda Engine orchestrates the distributed microservices transaction (Saga pattern):

![Camunda BPMN Workflow Design](file:///C:/Users/mrwis/.gemini/antigravity-ide/brain/47152e3f-781b-4226-a7cb-e3fceda2a001/camunda_workflow_diagram_1781286687990.png)
