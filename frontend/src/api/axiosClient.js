/* [Demo 3]
This configures our shared Axios HTTP client pointing to the Spring Boot backend (http://localhost:8080/api) so every page and component uses the same base URL and headers.
*/

import axios from 'axios';

const axiosClient = axios.create({
  baseURL: 'http://localhost:8080/api',
  headers: {
    'Content-Type': 'application/json',
  },
});

export default axiosClient;