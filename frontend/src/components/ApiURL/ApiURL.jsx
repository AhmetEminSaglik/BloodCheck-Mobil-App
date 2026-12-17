class ApiUrl {
    static localhost = "http://localhost:8081/api/1.0/";
    static remotehost = "https://bloodcheck.aesaglik.com/api/1.0/";
    // Gelistirmede .env.local dosyasina VITE_API_BASE_URL=http://localhost:8081/api/1.0/ yazilabilir.
    static BASE_URL = import.meta.env.VITE_API_BASE_URL || this.remotehost;

    static getBloodResultsUrl() {
        return `${this.BASE_URL}bloodresults`;
    }

    static getPatientsUrl() {
        return `${this.BASE_URL}patients`;
    }

    static getUsersUrl() {
        return `${this.BASE_URL}users`;
    }

    static getLoginUrl() {
        return `${this.BASE_URL}login`;
    }
}

export default ApiUrl;
