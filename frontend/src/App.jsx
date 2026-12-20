
import { useState } from 'react'
import './App.css'

// Demo exchange rate: update when the rate changes.
const USD_TO_INR = 92.3923

const formatPrice = (usdPrice) => {
  const inrPrice = usdPrice * USD_TO_INR

  return new Intl.NumberFormat('en-IN', {
    style: 'currency',
    currency: 'INR',
    maximumFractionDigits: 0,
  }).format(inrPrice)
}

function App() {
  const [search, setSearch] = useState('')
  const [products, setProducts] = useState([])
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')
  const [searched, setSearched] = useState(false)

  const handleSearch = async (e) => {
    e.preventDefault()

    if (!search.trim()) return

    setLoading(true)
    setError('')
    setSearched(true)

    try {
      const response = await fetch(
        `http://localhost:8080/api/search?q=${encodeURIComponent(search.trim())}`
      )

      if (!response.ok) {
        throw new Error(`Search failed: ${response.status}`)
      }

      const data = await response.json()
      setProducts(data)
    } catch (err) {
      setProducts([])
      setError(
        'Could not connect to the backend. Check that Spring Boot is running.'
      )
      console.error(err)
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="app">
      <header className="navbar">
        <h2 className="logo">
          Product<span>Discovery</span>
        </h2>

        <nav>
          <a href="/">Home</a>
          <a href="#products">Explore</a>
        </nav>
      </header>

      <main>
        <section className="hero">
          <p className="tagline">SMART PRODUCT SEARCH</p>

          <h1>
            Find exactly what
            <br />
            you're looking for.
          </h1>

          <p className="subtitle">
            Discover products with intelligent search and recommendations.
          </p>

          <form className="search-box" onSubmit={handleSearch}>
            <span>⌕</span>

            <input
              type="text"
              placeholder="Search products, brands, categories..."
              value={search}
              onChange={(e) => setSearch(e.target.value)}
            />

            <button type="submit" disabled={loading}>
              {loading ? 'Searching...' : 'Search'}
            </button>
          </form>
        </section>

        <section className="content" id="products">
          <div className="section-heading">
            <div>
              <h2>Explore Products</h2>
              <p>Find your next favourite product.</p>
            </div>

            {searched && !loading && !error && (
              <p>{products.length} results found</p>
            )}
          </div>

          {loading && (
            <div className="empty-state">
              <h3>Searching products...</h3>
            </div>
          )}

          {error && (
            <div className="empty-state">
              <h3>Something went wrong</h3>
              <p>{error}</p>
            </div>
          )}

          {!loading && !error && searched && products.length === 0 && (
            <div className="empty-state">
              <h3>No products found</h3>
              <p>Try searching with another keyword.</p>
            </div>
          )}

          {!loading && !error && !searched && (
            <div className="empty-state">
              <div className="empty-icon">⌕</div>
              <h3>Start discovering products</h3>
              <p>Search for products, brands or categories above.</p>
            </div>
          )}

          {!loading && !error && products.length > 0 && (
            <div className="product-grid">
              {products.map((result) => {
                const product = result.product

                return (
                  <article className="product-card" key={product.id}>
                    <div className="product-image">
  {product.imageUrl ? (
    <img
      src={product.imageUrl}
      alt={product.name}
    />
  ) : (
    <span>{product.category}</span>
  )}
</div>

                    <div className="product-details">
                      <p className="product-brand">{product.brand}</p>

                      <h3>{product.name}</h3>

                      <p className="product-description">
                        {product.description}
                      </p>

                      <div className="product-info">
                        <strong>
                          {formatPrice(product.price)}
                        </strong>

                        <span>⭐ {product.rating}</span>
                      </div>

                      <div className="product-footer">
                        <span>Stock: {product.stock}</span>
                        <span>Score: {result.score.toFixed(4)}</span>
                      </div>
                    </div>
                  </article>
                )
              })}
            </div>
          )}
        </section>
      </main>

      <footer>
        Product Discovery & Intelligent Search Platform
      </footer>
    </div>
  )
}

export default App
