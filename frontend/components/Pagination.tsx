import Link from "next/link";

interface PaginationProps {
    currentPage: number; // 1-indexed
    totalPages: number;
    totalElements: number;
    pageSize: number;
    basePath: string;
    itemLabel?: string;
}

function buildPageNumbers(currentPage: number, totalPages: number): Array<number | "ellipsis"> {
    if (totalPages <= 7) {
        return Array.from({ length: totalPages }, (_, index) => index + 1);
    }

    const pages: Array<number | "ellipsis"> = [1];

    if (currentPage > 3) {
        pages.push("ellipsis");
    }

    const start = Math.max(2, currentPage - 1);
    const end = Math.min(totalPages - 1, currentPage + 1);

    for (let page = start; page <= end; page++) {
        pages.push(page);
    }

    if (currentPage < totalPages - 2) {
        pages.push("ellipsis");
    }

    pages.push(totalPages);
    return pages;
}

export default function Pagination({
    currentPage,
    totalPages,
    totalElements,
    pageSize,
    basePath,
    itemLabel = "items",
}: PaginationProps) {
    if (totalElements === 0) {
        return null;
    }

    const safeTotalPages = Math.max(1, totalPages);
    const startItem = (currentPage - 1) * pageSize + 1;
    const endItem = Math.min(currentPage * pageSize, totalElements);
    const pageNumbers = buildPageNumbers(currentPage, safeTotalPages);

    const createHref = (page: number) => `${basePath}?page=${page}`;

    return (
        <div className="mt-8 flex flex-col sm:flex-row items-center justify-between gap-4 border-t border-gray-200 pt-6">
            <p className="text-sm text-gray-600">
                Showing <span className="font-semibold text-gray-900">{startItem}</span>–
                <span className="font-semibold text-gray-900">{endItem}</span> of{" "}
                <span className="font-semibold text-gray-900">{totalElements}</span> {itemLabel}
            </p>

            {safeTotalPages > 1 && (
                <nav aria-label="Pagination" className="flex items-center gap-1.5">
                    {currentPage > 1 ? (
                        <Link
                            href={createHref(currentPage - 1)}
                            className="px-3 py-1.5 rounded-lg border border-gray-300 bg-white text-sm font-medium text-gray-700 hover:bg-gray-50 transition-colors"
                        >
                            Previous
                        </Link>
                    ) : (
                        <span className="px-3 py-1.5 rounded-lg border border-gray-200 bg-gray-100 text-sm font-medium text-gray-400 cursor-not-allowed">
                            Previous
                        </span>
                    )}

                    {pageNumbers.map((entry, index) =>
                        entry === "ellipsis" ? (
                            <span key={`ellipsis-${index}`} className="px-2 py-1.5 text-sm text-gray-400">
                                ...
                            </span>
                        ) : entry === currentPage ? (
                            <span
                                key={entry}
                                aria-current="page"
                                className="px-3 py-1.5 rounded-lg bg-blue-600 text-sm font-semibold text-white shadow-sm"
                            >
                                {entry}
                            </span>
                        ) : (
                            <Link
                                key={entry}
                                href={createHref(entry)}
                                className="px-3 py-1.5 rounded-lg border border-gray-300 bg-white text-sm font-medium text-gray-700 hover:bg-gray-50 transition-colors"
                            >
                                {entry}
                            </Link>
                        )
                    )}

                    {currentPage < safeTotalPages ? (
                        <Link
                            href={createHref(currentPage + 1)}
                            className="px-3 py-1.5 rounded-lg border border-gray-300 bg-white text-sm font-medium text-gray-700 hover:bg-gray-50 transition-colors"
                        >
                            Next
                        </Link>
                    ) : (
                        <span className="px-3 py-1.5 rounded-lg border border-gray-200 bg-gray-100 text-sm font-medium text-gray-400 cursor-not-allowed">
                            Next
                        </span>
                    )}
                </nav>
            )}
        </div>
    );
}
