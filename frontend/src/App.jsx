import { useState, useEffect } from 'react'
import './App.css'

// Demo exchange rate: 1 USD = 92.3923 INR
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

  // Autocomplete states
  const [suggestions, setSuggestions] = useState([])
  const [showSuggestions, setShowSuggestions] = useState(false)
  const [selectedSuggestionIndex, setSelectedSuggestionIndex] = useState(-1)

  // Filter states
  const [category, setCategory] = useState('')
  const [brand, setBrand] = useState('')
  const [minPrice, setMinPrice] = useState('')
  const [maxPrice, setMaxPrice] = useState('')
  const [sortBy, setSortBy] = useState('')
  const [sortDir, setSortDir] = useState('asc')

  // Fetch Trie autocomplete suggestions
  useEffect(() => {
    const keyword = search.trim()

    setSelectedSuggestionIndex(-1)

    if (keyword.length < 2) {
      setSuggestions([])
      setShowSuggestions(false)
      return
    }

    const controller = new AbortController()

    const timer = setTimeout(async () => {
      try {
        const response = await fetch(
          `http://localhost:8080/api/search/autocomplete?q=${encodeURIComponent(keyword)}`,
          { signal: controller.signal }
        )

        if (!response.ok) {
          throw new Error('Autocomplete request failed')
        }

        const data = await response.json()

        setSuggestions(data)
        setShowSuggestions(data.length > 0)
      } catch (err) {
        if (err.name !== 'AbortError') {
          console.error('Autocomplete error:', err)
        }
      }
    }, 250)

    return () => {
      clearTimeout(timer)
      controller.abort()
    }
  }, [search])

  // Search products
  const handleSearch = async (e, searchTerm = search) => {
    e?.preventDefault()

    if (!searchTerm.trim()) return

    setShowSuggestions(false)
    setSuggestions([])
    setSelectedSuggestionIndex(-1)

    setLoading(true)
    setError('')
    setSearched(true)

    try {
      const params = new URLSearchParams()

      params.append('q', searchTerm.trim())

      if (category) params.append('category', category)

      if (brand.trim()) {
        params.append('brand', brand.trim())
      }

      if (minPrice !== '') {
        params.append(
          'minPrice',
          (Number(minPrice) / USD_TO_INR).toString()
        )
      }

      if (maxPrice !== '') {
        params.append(
          'maxPrice',
          (Number(maxPrice) / USD_TO_INR).toString()
        )
      }

      if (sortBy) {
        params.append('sortBy', sortBy)
      }

      params.append('sortDir', sortDir)

      const response = await fetch(
        `http://localhost:8080/api/search?${params.toString()}`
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

  // Select a suggestion
  const selectSuggestion = (suggestion) => {
    setSearch(suggestion)
    setShowSuggestions(false)
    setSuggestions([])
    setSelectedSuggestionIndex(-1)

    handleSearch(null, suggestion)
  }

  // Keyboard navigation
  const handleAutocompleteKeyDown = (e) => {
    if (e.key === 'Escape') {
      setShowSuggestions(false)
      setSelectedSuggestionIndex(-1)
      return
    }

    if (!showSuggestions || suggestions.length === 0) {
      return
    }

    if (e.key === 'ArrowDown') {
      e.preventDefault()

      setSelectedSuggestionIndex((current) =>
        current >= suggestions.length - 1 ? 0 : current + 1
      )
    }

    if (e.key === 'ArrowUp') {
      e.preventDefault()

      setSelectedSuggestionIndex((current) =>
        current <= 0 ? suggestions.length - 1 : current - 1
      )
    }

    if (e.key === 'Enter' && selectedSuggestionIndex >= 0) {
      e.preventDefault()
      selectSuggestion(suggestions[selectedSuggestionIndex])
    }
  }

  const clearFilters = () => {
    setCategory('')
    setBrand('')
    setMinPrice('')
    setMaxPrice('')
    setSortBy('')
    setSortDir('asc')
  }

  return (
    <div className="app">

      {/* Navbar */}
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

        {/* Hero section */}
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

            <div className="search-input-wrapper">
              <input
                type="text"
                placeholder="Search products, brands, categories..."
                value={search}
                onChange={(e) => setSearch(e.target.value)}
                onKeyDown={handleAutocompleteKeyDown}
                onFocus={() => {
                  if (suggestions.length > 0) {
                    setShowSuggestions(true)
                  }
                }}
              />

              {showSuggestions && suggestions.length > 0 && (
                <ul className="autocomplete-dropdown">
                  {suggestions.map((suggestion, index) => (
                    <li
  key={`${suggestion}-${index}`}
  className={
    selectedSuggestionIndex === index
      ? 'active-suggestion'
      : ''
  }
                      onMouseDown={(e) => e.preventDefault()}
                      onClick={() => selectSuggestion(suggestion)}
                    >
                      {suggestion}
                    </li>
                  ))}
                </ul>
              )}
            </div>

            <button type="submit" disabled={loading}>
              {loading ? 'Searching...' : 'Search'}
            </button>
          </form>
        </section>

        {/* Products section */}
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

          {/* Product filters */}
          <div className="filters">

            <select
              value={category}
              onChange={(e) => setCategory(e.target.value)}
            >
              <option value="">All Categories</option>
              <option value="smartphones">Smartphones</option>
              <option value="laptops">Laptops</option>
              <option value="mens-watches">Men's Watches</option>
              <option value="womens-watches">Women's Watches</option>
              <option value="mobile-accessories">Mobile Accessories</option>
            </select>

            <input
              type="text"
              placeholder="Brand"
              value={brand}
              onChange={(e) => setBrand(e.target.value)}
            />

            <input
              type="number"
              placeholder="Min price (₹)"
              min="0"
              value={minPrice}
              onChange={(e) => setMinPrice(e.target.value)}
            />

            <input
              type="number"
              placeholder="Max price (₹)"
              min="0"
              value={maxPrice}
              onChange={(e) => setMaxPrice(e.target.value)}
            />

            <select
              value={sortBy}
              onChange={(e) => setSortBy(e.target.value)}
            >
              <option value="">Sort by relevance</option>
              <option value="price">Price</option>
              <option value="rating">Rating</option>
              <option value="popularity">Popularity</option>
            </select>

            <select
              value={sortDir}
              onChange={(e) => setSortDir(e.target.value)}
            >
              <option value="asc">Low to High</option>
              <option value="desc">High to Low</option>
            </select>

            <button
              type="button"
              onClick={handleSearch}
              disabled={loading}
            >
              Apply Filters
            </button>

            <button
              type="button"
              onClick={clearFilters}
            >
              Clear Filters
            </button>

          </div>

          {/* Loading state */}
          {loading && (
            <div className="empty-state">
              <h3>Searching products...</h3>
            </div>
          )}

          {/* Error state */}
          {error && (
            <div className="empty-state">
              <h3>Something went wrong</h3>
              <p>{error}</p>
            </div>
          )}

          {/* No products found */}
          {!loading && !error && searched && products.length === 0 && (
            <div className="empty-state">
              <h3>No products found</h3>
              <p>Try searching with another keyword or filters.</p>
            </div>
          )}

          {/* Initial state */}
          {!loading && !error && !searched && (
            <div className="empty-state">
              <div className="empty-icon">⌕</div>
              <h3>Start discovering products</h3>
              <p>Search for products, brands or categories above.</p>
            </div>
          )}

          {/* Product cards */}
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
                      <p className="product-brand">
                        {product.brand}
                      </p>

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
                        <span>
                          Score: {result.score.toFixed(4)}
                        </span>
                      </div>
                    </div>
                  </article>
                )
              })}
            </div>
          )}

        </section>
      </main>

      {/* Footer */}
      <footer>
        Product Discovery & Intelligent Search Platform
      </footer>

    </div>
  )
}

export default App
