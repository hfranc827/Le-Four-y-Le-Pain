import Link from "next/link";
import {
  ArrowRight,
  ShoppingBag,
  Menu,
  Pizza,
  Sandwich,
  Coffee,
  MapPin,
  Clock3,
  Star,
} from "lucide-react";

const categories = [
  {
    name: "Pizzas",
    description: "Elaboradas artesanalmente",
    icon: Pizza,
  },
  {
    name: "Hamburguesas",
    description: "Sabor en cada mordida",
    icon: Sandwich,
  },
  {
    name: "Bebidas",
    description: "El complemento perfecto",
    icon: Coffee,
  },
];

const products = [
  {
    name: "Pizza Pepperoni",
    description: "Mozzarella, pepperoni y nuestra salsa especial.",
    price: "S/ 32.90",
    image:
      "https://images.unsplash.com/photo-1628840042765-356cda07504e?w=900&q=85",
    tag: "Más popular",
  },
  {
    name: "Pizza Margarita",
    description: "Tomate, mozzarella fresca y albahaca.",
    price: "S/ 29.90",
    image:
      "https://images.unsplash.com/photo-1579751626657-72bc17010498?w=900&q=85",
    tag: "Artesanal",
  },
  {
    name: "Burger DÉLICE",
    description: "Carne, queso cheddar, vegetales y salsa de la casa.",
    price: "S/ 25.90",
    image:
      "https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=900&q=85",
    tag: "Favorita",
  },
];

export default function Home() {
  return (
    <main className="min-h-screen bg-[#FFF9F3] text-[#242424]">
      {/* HEADER */}
      <header className="sticky top-0 z-50 border-b border-[#5B001A]/10 bg-[#FFF9F3]/95 backdrop-blur-md">
        <div className="mx-auto flex max-w-7xl items-center justify-between px-5 py-4 lg:px-10">
          <Link href="/" className="leading-none">
            <span className="font-serif text-3xl font-bold tracking-[0.12em] text-[#5B001A]">
              DÉLICE
            </span>
            <span className="mt-1 block text-center text-[9px] tracking-[0.35em] text-[#A87932]">
              PIZZA & BURGER
            </span>
          </Link>

          <nav className="hidden items-center gap-9 text-sm font-medium md:flex">
            <Link href="#inicio" className="text-[#5B001A]">Inicio</Link>
            <Link href="#menu" className="transition hover:text-[#A87932]">Nuestro menú</Link>
            <Link href="#destacados" className="transition hover:text-[#A87932]">Destacados</Link>
            <Link href="#nosotros" className="transition hover:text-[#A87932]">Nosotros</Link>
          </nav>

          <div className="flex items-center gap-3">
            <Link
              href="/login"
              className="hidden text-sm font-semibold text-[#5B001A] transition hover:text-[#A87932] sm:block"
            >
              Iniciar sesión
            </Link>
            <Link
              href="/carrito"
              aria-label="Ver carrito"
              className="flex h-11 w-11 items-center justify-center rounded-full bg-[#5B001A] text-white transition hover:bg-[#7A1832]"
            >
              <ShoppingBag size={19} />
            </Link>
            <button
              aria-label="Abrir menú"
              className="flex h-11 w-11 items-center justify-center rounded-full border border-[#5B001A]/15 md:hidden"
            >
              <Menu size={21} />
            </button>
          </div>
        </div>
      </header>

      {/* HERO */}
      <section id="inicio" className="relative overflow-hidden bg-[#5B001A]">
        <div className="absolute inset-0 bg-[radial-gradient(circle_at_15%_20%,rgba(255,193,7,0.12),transparent_35%)]" />

        <div className="relative mx-auto grid max-w-7xl items-center gap-12 px-5 py-16 md:grid-cols-2 md:py-24 lg:px-10">
          <div className="max-w-xl text-[#FFF3E6]">
            <div className="mb-6 inline-flex items-center gap-2 rounded-full border border-[#FFC107]/40 px-4 py-2 text-xs tracking-[0.18em] text-[#FFC107]">
              <Star size={13} fill="currentColor" />
              SABOR QUE ENAMORA
            </div>

            <h1 className="font-serif text-5xl font-semibold leading-[1.12] sm:text-6xl lg:text-7xl">
              Momentos
              <span className="block italic text-[#FFC107]">deliciosos</span>
              comienzan aquí.
            </h1>

            <p className="mt-6 max-w-md text-base leading-7 text-[#FFF3E6]/75">
              Descubre el placer de disfrutar pizzas artesanales y
              hamburguesas irresistibles, preparadas con pasión y sabor.
            </p>

            <div className="mt-9 flex flex-wrap items-center gap-4">
              <Link
                href="#menu"
                className="inline-flex items-center gap-3 rounded-full bg-[#FFC107] px-7 py-4 text-sm font-bold text-[#5B001A] transition hover:bg-[#FFD54F]"
              >
                Explorar menú
                <ArrowRight size={18} />
              </Link>

              <Link
                href="#destacados"
                className="rounded-full border border-white/30 px-7 py-4 text-sm font-semibold text-white transition hover:bg-white/10"
              >
                Ver destacados
              </Link>
            </div>

            <div className="mt-12 flex items-center gap-8 border-t border-white/15 pt-7">
              <div>
                <p className="font-serif text-2xl text-[#FFC107]">100%</p>
                <p className="mt-1 text-xs text-white/65">Sabor y calidad</p>
              </div>
              <div>
                <p className="font-serif text-2xl text-[#FFC107]">Fresh</p>
                <p className="mt-1 text-xs text-white/65">Ingredientes frescos</p>
              </div>
            </div>
          </div>

          <div className="relative mx-auto w-full max-w-xl">
            <div className="absolute -inset-5 rounded-full border border-[#FFC107]/20" />
            <div className="absolute -inset-10 rounded-full border border-white/10" />
            <div
              className="relative aspect-square overflow-hidden rounded-full border-[10px] border-[#FFC107]/20 bg-cover bg-center shadow-2xl"
              style={{
                backgroundImage:
                  "url('https://images.unsplash.com/photo-1513104890138-7c749659a591?w=1200&q=90')",
              }}
            />
            <div className="absolute bottom-8 left-0 rounded-2xl border border-white/10 bg-[#FFF3E6] px-5 py-4 shadow-xl">
              <p className="text-xs font-medium text-[#8B6A58]">Hecho con pasión</p>
              <p className="mt-1 font-serif text-lg font-bold text-[#5B001A]">
                A tu manera.
              </p>
            </div>
          </div>
        </div>
      </section>

      {/* CATEGORIES */}
      <section id="menu" className="mx-auto max-w-7xl px-5 py-20 lg:px-10">
        <div className="text-center">
          <p className="text-xs font-bold tracking-[0.3em] text-[#A87932]">
            DESCUBRE NUESTROS SABORES
          </p>
          <h2 className="mt-3 font-serif text-4xl font-semibold text-[#5B001A]">
            ¿Qué se te antoja hoy?
          </h2>
          <p className="mx-auto mt-4 max-w-lg text-sm leading-6 text-[#746A65]">
            Encuentra tu favorito y disfruta una experiencia llena de sabor.
          </p>
        </div>

        <div className="mt-12 grid gap-5 sm:grid-cols-3">
          {categories.map((category) => {
            const Icon = category.icon;

            return (
              <Link
                href="/menu"
                key={category.name}
                className="group rounded-2xl border border-[#5B001A]/10 bg-white p-8 text-center transition duration-300 hover:-translate-y-1 hover:border-[#A87932]/50 hover:shadow-xl"
              >
                <div className="mx-auto flex h-16 w-16 items-center justify-center rounded-full bg-[#5B001A]/5 text-[#5B001A] transition group-hover:bg-[#5B001A] group-hover:text-white">
                  <Icon size={27} strokeWidth={1.5} />
                </div>
                <h3 className="mt-5 font-serif text-xl font-bold text-[#5B001A]">
                  {category.name}
                </h3>
                <p className="mt-2 text-sm text-[#887D76]">
                  {category.description}
                </p>
                <span className="mt-5 inline-flex items-center gap-2 text-xs font-bold text-[#A87932]">
                  Explorar <ArrowRight size={14} />
                </span>
              </Link>
            );
          })}
        </div>
      </section>

      {/* FEATURED PRODUCTS */}
      <section id="destacados" className="bg-[#F4EADF] py-20">
        <div className="mx-auto max-w-7xl px-5 lg:px-10">
          <div className="flex flex-col justify-between gap-5 sm:flex-row sm:items-end">
            <div>
              <p className="text-xs font-bold tracking-[0.3em] text-[#A87932]">
                SELECCIÓN ESPECIAL
              </p>
              <h2 className="mt-3 font-serif text-4xl font-semibold text-[#5B001A]">
                Los favoritos de DÉLICE
              </h2>
            </div>
            <Link
              href="/menu"
              className="inline-flex items-center gap-2 text-sm font-bold text-[#5B001A] transition hover:text-[#A87932]"
            >
              Ver todo el menú <ArrowRight size={17} />
            </Link>
          </div>

          <div className="mt-10 grid gap-7 sm:grid-cols-2 lg:grid-cols-3">
            {products.map((product) => (
              <article
                key={product.name}
                className="group overflow-hidden rounded-2xl bg-white shadow-sm transition duration-300 hover:-translate-y-1 hover:shadow-xl"
              >
                <div
                  className="relative aspect-[4/3] overflow-hidden bg-cover bg-center transition duration-500 group-hover:scale-[1.02]"
                  style={{ backgroundImage: `url('${product.image}')` }}
                >
                  <span className="absolute left-4 top-4 rounded-full bg-[#FFC107] px-4 py-2 text-[10px] font-bold uppercase tracking-wider text-[#5B001A]">
                    {product.tag}
                  </span>
                </div>

                <div className="p-6">
                  <div className="flex items-start justify-between gap-3">
                    <h3 className="font-serif text-xl font-bold text-[#5B001A]">
                      {product.name}
                    </h3>
                    <span className="whitespace-nowrap text-sm font-bold text-[#A87932]">
                      {product.price}
                    </span>
                  </div>
                  <p className="mt-3 text-sm leading-6 text-[#887D76]">
                    {product.description}
                  </p>
                  <Link
                    href="/menu"
                    className="mt-6 inline-flex w-full items-center justify-center gap-2 rounded-xl bg-[#5B001A] px-5 py-3 text-sm font-semibold text-white transition hover:bg-[#7A1832]"
                  >
                    Ver producto <ArrowRight size={16} />
                  </Link>
                </div>
              </article>
            ))}
          </div>
        </div>
      </section>

      {/* ABOUT */}
      <section id="nosotros" className="mx-auto grid max-w-7xl gap-12 px-5 py-20 md:grid-cols-2 md:items-center lg:px-10">
        <div className="relative min-h-[340px] overflow-hidden rounded-3xl bg-[#5B001A]">
          <div
            className="absolute inset-0 bg-cover bg-center opacity-90"
            style={{
              backgroundImage:
                "url('https://images.unsplash.com/photo-1571407970349-bc81e7e96d47?w=1100&q=85')",
            }}
          />
          <div className="absolute inset-0 bg-gradient-to-t from-[#5B001A]/80 to-transparent" />
          <p className="absolute bottom-7 left-7 font-serif text-3xl italic text-white">
            El placer está en los detalles.
          </p>
        </div>

        <div>
          <p className="text-xs font-bold tracking-[0.3em] text-[#A87932]">
            NUESTRA ESENCIA
          </p>
          <h2 className="mt-4 font-serif text-4xl font-semibold leading-tight text-[#5B001A]">
            Más que comida,
            <span className="block italic">una experiencia.</span>
          </h2>
          <p className="mt-6 text-sm leading-7 text-[#746A65]">
            En DÉLICE creemos que los mejores momentos se comparten alrededor
            de una buena comida. Por eso, cuidamos cada detalle para ofrecerte
            sabores que quieras volver a disfrutar.
          </p>

          <div className="mt-8 flex flex-wrap gap-6 text-sm text-[#5B001A]">
            <span className="flex items-center gap-2">
              <MapPin size={17} /> Atención cercana
            </span>
            <span className="flex items-center gap-2">
              <Clock3 size={17} /> Sabor en cada momento
            </span>
          </div>
        </div>
      </section>

      {/* FOOTER */}
      <footer className="bg-[#3D0012] text-[#FFF3E6]">
        <div className="mx-auto grid max-w-7xl gap-10 px-5 py-14 sm:grid-cols-2 lg:grid-cols-4 lg:px-10">
          <div>
            <h2 className="font-serif text-3xl font-bold tracking-widest text-white">
              DÉLICE
            </h2>
            <p className="mt-2 text-[10px] tracking-[0.35em] text-[#FFC107]">
              PIZZA & BURGER
            </p>
            <p className="mt-5 max-w-xs text-sm leading-6 text-white/60">
              El sabor que convierte cada momento en algo especial.
            </p>
          </div>

          <div>
            <h3 className="font-semibold">Explora</h3>
            <div className="mt-5 flex flex-col gap-3 text-sm text-white/60">
              <Link href="#inicio" className="hover:text-[#FFC107]">Inicio</Link>
              <Link href="#menu" className="hover:text-[#FFC107]">Nuestro menú</Link>
              <Link href="#destacados" className="hover:text-[#FFC107]">Destacados</Link>
            </div>
          </div>

          <div>
            <h3 className="font-semibold">Contáctanos</h3>
            <p className="mt-5 text-sm leading-6 text-white/60">
              Escríbenos para conocer nuestros productos y realizar tus pedidos.
            </p>
          </div>

          <div>
            <h3 className="font-semibold">Síguenos</h3>
            <div className="mt-5 flex gap-3">
              <Link href="#" aria-label="Instagram" className="rounded-full border border-white/20 p-3 transition hover:bg-white/10">
                <span className="text-sm font-bold">IG</span>
              </Link>
              <Link href="#" aria-label="Facebook" className="rounded-full border border-white/20 p-3 transition hover:bg-white/10">
                <span className="text-sm font-bold">f</span>
              </Link>
            </div>
          </div>
        </div>

        <div className="border-t border-white/10 px-5 py-5 text-center text-xs text-white/40">
          © 2026 DÉLICE Pizza & Burger. Todos los derechos reservados.
        </div>
      </footer>
    </main>
  );
}
