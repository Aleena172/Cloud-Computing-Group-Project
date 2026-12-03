Homepage:
-
- Introduce Serverless Workflow Optimiser
- Explain the project's purpose
- Add a button to create a new workflow

Workflow Builder:
- 
- Allow users to add/remove tasks
- State task execution order & dependencies
- Enter max budget & execution time requirements
- Select optimisation by preferences
- Configure optional memory limits

Results Dashboard:
-
- Display recommended memory allocations
- Show predicted execution time & cost
- Compare EASW with the greedy algorithm 
- Display results using charts & tables

Model Comparison:
-
- Compare the original & cold-start-aware models
- Show predicted vs action execution times
- Highlight the impact of cold starts

Planned Technologies:
-
- Frontend: React, JavaScript, HTML, CSS
- Backend: Java Spring Boot
- Cloud: AWS Lambda, Step Functions, DynamoDB, API Gateway, S3, CloudFront & CloudWatch

Data Flow:
- 1 - User creates a workflow in react
- 2 - React sends workflow requirements to Spring Boot
- 3 - Backend communicates with the optimiser
- 4 - Optimiser recommend suitable memory configurations
- 5 - Results are returned to frontend
- 6 - Dashboard displays recommendations & comparisons