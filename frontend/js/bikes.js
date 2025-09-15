// Bikes page functionality
class BikesManager {
    constructor() {
        this.allBikes = [];
        this.filteredBikes = [];
        this.init();
    }

    init() {
        this.loadBikes();
        this.setupEventListeners();
    }

    async loadBikes() {
        const bikesGrid = document.getElementById('bikesGrid');
        const loadingSpinner = document.getElementById('loadingSpinner');
        const noResults = document.getElementById('noResults');

        try {
            loadingSpinner.style.display = 'block';
            bikesGrid.innerHTML = '';
            noResults.style.display = 'none';

            if (window.app && window.app.isConnected) {
                // Try to load from API
                const response = await fetch(`${window.app.apiBaseUrl}/bikes`);
                if (response.ok) {
                    this.allBikes = await response.json();
                } else {
                    this.allBikes = this.getMockBikes();
                }
            } else {
                this.allBikes = this.getMockBikes();
            }

            this.filteredBikes = [...this.allBikes];
            this.renderBikes();

        } catch (error) {
            console.log('Failed to load bikes from API, using mock data:', error.message);
            this.allBikes = this.getMockBikes();
            this.filteredBikes = [...this.allBikes];
            this.renderBikes();
        } finally {
            loadingSpinner.style.display = 'none';
        }
    }

    getMockBikes() {
        return [
            {
                id: 1,
                make: 'Honda',
                model: 'CBR600RR',
                year: 2023,
                type: 'SPORT',
                basePriceHourly: 2075,
                basePriceDaily: 12450,
                basePriceMonthly: 249000,
                description: 'High-performance sports bike perfect for city rides',
                status: { displayName: 'Available' },
                imageUrl: 'https://images.unsplash.com/photo-1558618047-3c8c76ca7d13?w=500&h=300&fit=crop&crop=center'
            },
            {
                id: 2,
                make: 'Yamaha',
                model: 'MT-07',
                year: 2023,
                type: 'STANDARD',
                basePriceHourly: 1660,
                basePriceDaily: 9960,
                basePriceMonthly: 207500,
                description: 'Naked bike with excellent handling and comfort',
                status: { displayName: 'Available' },
                imageUrl: 'https://images.unsplash.com/photo-1568772585407-9361f9bf3a87?w=500&h=300&fit=crop&crop=center'
            },
            {
                id: 3,
                make: 'Kawasaki',
                model: 'Ninja 650',
                year: 2023,
                type: 'SPORT',
                basePriceHourly: 1826,
                basePriceDaily: 10790,
                basePriceMonthly: 224100,
                description: 'Sport touring bike ideal for longer rides',
                status: { displayName: 'Available' },
                imageUrl: 'https://images.unsplash.com/photo-1571019613454-1cb2f99b2d8b?w=500&h=300&fit=crop&crop=center'
            },
            {
                id: 4,
                make: 'Honda',
                model: 'Shadow',
                year: 2023,
                type: 'CRUISER',
                basePriceHourly: 1494,
                basePriceDaily: 8300,
                basePriceMonthly: 166000,
                description: 'Classic cruiser for comfortable long rides',
                status: { displayName: 'Available' },
                imageUrl: 'https://images.unsplash.com/photo-1558618047-3c8c76ca7d13?w=500&h=300&fit=crop&crop=center'
            },
            {
                id: 5,
                make: 'Suzuki',
                model: 'GSX-R750',
                year: 2023,
                type: 'SPORT',
                basePriceHourly: 30,
                basePriceDaily: 180,
                basePriceMonthly: 3500,
                description: 'Track-ready sport bike with advanced technology',
                status: { displayName: 'Available' },
                imageUrl: 'https://images.unsplash.com/photo-1568772585407-9361f9bf3a87?w=500&h=300&fit=crop&crop=center'
            },
            {
                id: 6,
                make: 'Yamaha',
                model: 'FJR1300',
                year: 2023,
                type: 'TOURING',
                basePriceHourly: 28,
                basePriceDaily: 160,
                basePriceMonthly: 3200,
                description: 'Premium touring bike for long-distance comfort',
                status: { displayName: 'Available' },
                imageUrl: 'https://images.unsplash.com/photo-1571019613454-1cb2f99b2d8b?w=500&h=300&fit=crop&crop=center'
            }
        ];
    }

    renderBikes() {
        const bikesGrid = document.getElementById('bikesGrid');
        const noResults = document.getElementById('noResults');

        if (this.filteredBikes.length === 0) {
            bikesGrid.innerHTML = '';
            noResults.style.display = 'block';
            return;
        }

        noResults.style.display = 'none';
        bikesGrid.innerHTML = '';

        this.filteredBikes.forEach(bike => {
            const bikeCard = this.createBikeCard(bike);
            bikesGrid.appendChild(bikeCard);
        });
    }

    createBikeCard(bike) {
        const col = document.createElement('div');
        col.className = 'col-lg-4 col-md-6 mb-4';

        const statusClass = bike.status.displayName === 'Available' ? 'bg-success' : 'bg-warning';
        const typeDisplay = this.getTypeDisplayName(bike.type);

        col.innerHTML = `
            <div class="card bike-card h-100">
                <img src="https://via.placeholder.com/400x250/007bff/ffffff?text=${bike.make}+${bike.model}" 
                     class="card-img-top" alt="${bike.make} ${bike.model}" style="height: 250px; object-fit: cover;">
                <div class="card-body">
                    <div class="d-flex justify-content-between align-items-start mb-2">
                        <h5 class="card-title">${bike.year} ${bike.make} ${bike.model}</h5>
                        <span class="badge ${statusClass} status-badge">${bike.status.displayName}</span>
                    </div>
                    <p class="text-muted small mb-2">
                        <i class="fas fa-tag"></i> ${typeDisplay}
                    </p>
                    <p class="card-text text-muted">${bike.description}</p>
                    <div class="row text-center mb-3">
                        <div class="col-4">
                            <small class="text-muted">Hourly</small>
                            <div class="fw-bold text-primary">₹${bike.basePriceHourly.toLocaleString()}</div>
                        </div>
                        <div class="col-4">
                            <small class="text-muted">Daily</small>
                            <div class="fw-bold text-primary">₹${bike.basePriceDaily.toLocaleString()}</div>
                        </div>
                        <div class="col-4">
                            <small class="text-muted">Monthly</small>
                            <div class="fw-bold text-primary">₹${bike.basePriceMonthly.toLocaleString()}</div>
                        </div>
                    </div>
                </div>
                <div class="card-footer bg-white border-0">
                    <div class="d-grid gap-2">
                        <button class="btn btn-primary" onclick="bikesManager.viewBikeDetails(${bike.id})">
                            <i class="fas fa-eye"></i> View Details
                        </button>
                        <button class="btn btn-outline-primary" onclick="bikesManager.rentBike(${bike.id})">
                            <i class="fas fa-calendar-plus"></i> Rent Now
                        </button>
                    </div>
                </div>
            </div>
        `;

        return col;
    }

    getTypeDisplayName(type) {
        const typeMap = {
            'SPORT': 'Sport',
            'CRUISER': 'Cruiser',
            'TOURING': 'Touring',
            'STANDARD': 'Standard'
        };
        return typeMap[type] || type;
    }

    filterBikes() {
        const makeFilter = document.getElementById('makeFilter').value;
        const typeFilter = document.getElementById('typeFilter').value;
        const priceFilter = document.getElementById('priceFilter').value;

        this.filteredBikes = this.allBikes.filter(bike => {
            const matchesMake = !makeFilter || bike.make === makeFilter;
            const matchesType = !typeFilter || bike.type === typeFilter;
            const matchesPrice = !priceFilter || bike.basePriceHourly <= parseInt(priceFilter);

            return matchesMake && matchesType && matchesPrice;
        });

        this.renderBikes();
    }

    viewBikeDetails(bikeId) {
        if (window.app && window.app.isConnected) {
            window.location.href = `bike-details.html?id=${bikeId}`;
        } else {
            window.app?.showAlert('Backend is not connected. Please check the API connection.', 'warning');
        }
    }

    rentBike(bikeId) {
        if (window.authManager && window.authManager.isAuthenticated()) {
            window.location.href = `rent-bike.html?id=${bikeId}`;
        } else {
            window.app?.showAlert('Please login to rent a bike.', 'info');
            setTimeout(() => {
                window.location.href = 'login.html';
            }, 2000);
        }
    }

    setupEventListeners() {
        // Auto-filter when dropdowns change
        document.getElementById('makeFilter')?.addEventListener('change', () => this.filterBikes());
        document.getElementById('typeFilter')?.addEventListener('change', () => this.filterBikes());
        document.getElementById('priceFilter')?.addEventListener('change', () => this.filterBikes());
    }
}

// Initialize bikes manager when DOM is loaded
document.addEventListener('DOMContentLoaded', function() {
    window.bikesManager = new BikesManager();
});
